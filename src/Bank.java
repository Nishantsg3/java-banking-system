import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Bank {

    Connection con = DBConnection.getConnection();
    PreparedStatement pst;

    // ----------------------------- LOG TRANSACTION ----------------------------- //
    public void logTransaction(long acc_no, String type, double amount) throws SQLException {
        String sql = "INSERT INTO transactions (acc_no, type, amount) VALUES (?, ?, ?)";
        pst = con.prepareStatement(sql);
        pst.setLong(1, acc_no);
        pst.setString(2, type);
        pst.setDouble(3, amount);
        pst.executeUpdate();
    }

    // ----------------------------- REGISTER ACCOUNT ----------------------------- //
    public void newRegistration(long acc_no, String name, long contact, String address, double balance, String pin) throws Exception {
        String sql = "INSERT INTO accounts (acc_no, name, contact, address, balance, pin) VALUES (?, ?, ?, ?, ?, ?)";
        pst = con.prepareStatement(sql);
        pst.setLong(1, acc_no);
        pst.setString(2, name);
        pst.setLong(3, contact);
        pst.setString(4, address);
        pst.setDouble(5, balance);
        pst.setString(6, PINUtil.hashPIN(pin));
        pst.executeUpdate();
        System.out.println("Account created successfully!");
    }

    // ----------------------------- PIN VERIFY ----------------------------- //
    public boolean verifyPIN(long acc_no, String enteredPin) throws Exception {
        String sql = "SELECT pin FROM accounts WHERE acc_no = ?";
        pst = con.prepareStatement(sql);
        pst.setLong(1, acc_no);
        ResultSet rs = pst.executeQuery();
        if (rs.next()) {
            String storedHash = rs.getString("pin");
            return storedHash.equals(PINUtil.hashPIN(enteredPin));
        }
        return false;
    }

    // ----------------------------- CHANGE PIN ----------------------------- //
    public void changePIN(long acc_no, String oldPin, String newPin) throws Exception {
        if (!verifyPIN(acc_no, oldPin)) {
            System.out.println("Incorrect old PIN. PIN not changed.");
            return;
        }
        String sql = "UPDATE accounts SET pin = ? WHERE acc_no = ?";
        pst = con.prepareStatement(sql);
        pst.setString(1, PINUtil.hashPIN(newPin));
        pst.setLong(2, acc_no);
        int rows = pst.executeUpdate();
        if (rows > 0) System.out.println("PIN changed successfully!");
        else System.out.println("Account not found. PIN change failed.");
    }

    // ----------------------------- RECOVER PIN (by verifying contact) ----------------------------- //
    public void recoverPIN(long acc_no, long contact, String newPin) throws Exception {
        String sql = "SELECT contact FROM accounts WHERE acc_no = ?";
        pst = con.prepareStatement(sql);
        pst.setLong(1, acc_no);
        ResultSet rs = pst.executeQuery();
        if (rs.next()) {
            long storedContact = rs.getLong("contact");
            if (storedContact != contact) {
                System.out.println("Contact doesn't match our records. Cannot recover PIN.");
                return;
            }
            // contact matches -> update PIN
            String upd = "UPDATE accounts SET pin = ? WHERE acc_no = ?";
            PreparedStatement pst2 = con.prepareStatement(upd);
            pst2.setString(1, PINUtil.hashPIN(newPin));
            pst2.setLong(2, acc_no);
            int rows = pst2.executeUpdate();
            if (rows > 0) System.out.println("PIN reset successfully!");
            else System.out.println("Account not found. PIN reset failed.");
        } else {
            System.out.println("Account not found.");
        }
    }

    // ----------------------------- DEPOSIT ----------------------------- //
    public void depositMoney(long acc_no, double amount) throws SQLException {
        String sql = "UPDATE accounts SET balance = balance + ? WHERE acc_no = ?";
        pst = con.prepareStatement(sql);
        pst.setDouble(1, amount);
        pst.setLong(2, acc_no);
        int rows = pst.executeUpdate();
        if (rows > 0) {
            logTransaction(acc_no, "DEPOSIT", amount);
            System.out.println("Amount deposited successfully!");
        } else {
            System.out.println("Account not found!");
        }
    }

    // ----------------------------- WITHDRAW ----------------------------- //
    public void withdrawMoney(long acc_no, double amount) throws SQLException {
        String checkSql = "SELECT balance FROM accounts WHERE acc_no = ?";
        PreparedStatement pstCheck = con.prepareStatement(checkSql);
        pstCheck.setLong(1, acc_no);
        ResultSet rs = pstCheck.executeQuery();
        if (rs.next()) {
            double bal = rs.getDouble("balance");
            if (bal >= amount) {
                String updateSql = "UPDATE accounts SET balance = balance - ? WHERE acc_no = ?";
                PreparedStatement pstUpdate = con.prepareStatement(updateSql);
                pstUpdate.setDouble(1, amount);
                pstUpdate.setLong(2, acc_no);
                pstUpdate.executeUpdate();
                logTransaction(acc_no, "WITHDRAW", amount);
                System.out.println("Amount withdrawn successfully!");
            } else {
                System.out.println("Insufficient balance!");
            }
        } else {
            System.out.println("Account not found!");
        }
    }

    // ----------------------------- MONEY TRANSFER (atomic) ----------------------------- //
    // transfers amount from fromAcc to toAcc (both long). Logs two transactions.
    public void transferMoney(long fromAcc, long toAcc, double amount) throws SQLException {
        if (fromAcc == toAcc) {
            System.out.println("Cannot transfer to the same account.");
            return;
        }
        // start transaction
        try {
            con.setAutoCommit(false);

            // check source balance
            String checkSql = "SELECT balance FROM accounts WHERE acc_no = ?";
            PreparedStatement pstCheck = con.prepareStatement(checkSql);
            pstCheck.setLong(1, fromAcc);
            ResultSet rs = pstCheck.executeQuery();
            if (!rs.next()) {
                System.out.println("Source account not found.");
                con.rollback();
                return;
            }
            double fromBal = rs.getDouble("balance");
            if (fromBal < amount) {
                System.out.println("Insufficient balance in source account.");
                con.rollback();
                return;
            }

            // check target existence
            PreparedStatement pstCheck2 = con.prepareStatement(checkSql);
            pstCheck2.setLong(1, toAcc);
            ResultSet rs2 = pstCheck2.executeQuery();
            if (!rs2.next()) {
                System.out.println("Target account not found.");
                con.rollback();
                return;
            }

            // withdraw from source
            String withdrawSql = "UPDATE accounts SET balance = balance - ? WHERE acc_no = ?";
            PreparedStatement pstWithdraw = con.prepareStatement(withdrawSql);
            pstWithdraw.setDouble(1, amount);
            pstWithdraw.setLong(2, fromAcc);
            pstWithdraw.executeUpdate();

            // deposit to target
            String depositSql = "UPDATE accounts SET balance = balance + ? WHERE acc_no = ?";
            PreparedStatement pstDeposit = con.prepareStatement(depositSql);
            pstDeposit.setDouble(1, amount);
            pstDeposit.setLong(2, toAcc);
            pstDeposit.executeUpdate();

            // log both transactions
            logTransaction(fromAcc, "WITHDRAW", amount);
            logTransaction(toAcc, "DEPOSIT", amount);

            con.commit();
            System.out.println("Transfer successful: ₹" + amount + " from " + fromAcc + " to " + toAcc);
        } catch (SQLException e) {
            con.rollback();
            System.out.println("Transfer failed: " + e.getMessage());
        } finally {
            con.setAutoCommit(true);
        }
    }

    // ----------------------------- CLOSE ACCOUNT ----------------------------- //
    public void closeAccount(long acc_no) throws SQLException {
        String sql = "DELETE FROM accounts WHERE acc_no = ?";
        pst = con.prepareStatement(sql);
        pst.setLong(1, acc_no);
        int rows = pst.executeUpdate();
        if (rows > 0) System.out.println("Account closed successfully!");
        else System.out.println("Account not found!");
    }

    // ----------------------------- CHECK BALANCE ----------------------------- //
    public double checkBalance(long acc_no) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE acc_no = ?";
        pst = con.prepareStatement(sql);
        pst.setLong(1, acc_no);
        ResultSet rs = pst.executeQuery();
        if (rs.next()) {
            return rs.getDouble("balance");
        }
        return -1;
    }

    // ----------------------------- UPDATE CONTACT ----------------------------- //
    public void updateContact(long acc_no, long newContact) throws SQLException {
        String sql = "UPDATE accounts SET contact = ? WHERE acc_no = ?";
        pst = con.prepareStatement(sql);
        pst.setLong(1, newContact);
        pst.setLong(2, acc_no);
        int rows = pst.executeUpdate();
        if (rows > 0) System.out.println("Contact updated successfully!");
        else System.out.println("Account not found!");
    }

    // ----------------------------- UPDATE ADDRESS ----------------------------- //
    public void updateAddress(long acc_no, String newAddress) throws SQLException {
        String sql = "UPDATE accounts SET address = ? WHERE acc_no = ?";
        pst = con.prepareStatement(sql);
        pst.setString(1, newAddress);
        pst.setLong(2, acc_no);
        int rows = pst.executeUpdate();
        if (rows > 0) System.out.println("Address updated successfully!");
        else System.out.println("Account not found!");
    }

    // ----------------------------- MINI STATEMENT (LAST 5) ----------------------------- //
    public void miniStatement(long acc_no) throws SQLException {
        String sql = "SELECT id, acc_no, type, amount, date_time FROM transactions WHERE acc_no = ? ORDER BY id DESC LIMIT 5";
        pst = con.prepareStatement(sql);
        pst.setLong(1, acc_no);
        ResultSet rs = pst.executeQuery();
        System.out.println("\n------ LAST 5 TRANSACTIONS ------");
        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.printf("%s | %s | ₹%.2f\n", rs.getTimestamp("date_time"), rs.getString("type"), rs.getDouble("amount"));
        }
        if (!found) System.out.println("No transactions found!");
        System.out.println("---------------------------------\n");
    }

    // ----------------------------- FULL STATEMENT (all) ----------------------------- //
    public void fullStatement(long acc_no) throws SQLException {
        // fetch current balance and sums to compute opening balance
        String balSql = "SELECT balance FROM accounts WHERE acc_no = ?";
        PreparedStatement pstBal = con.prepareStatement(balSql);
        pstBal.setLong(1, acc_no);
        ResultSet rsBal = pstBal.executeQuery();
        if (!rsBal.next()) {
            System.out.println("Account not found!");
            return;
        }
        double currentBalance = rsBal.getDouble("balance");

        // compute net of transactions: deposits - withdrawals
        String sumSql = "SELECT SUM(CASE WHEN type='DEPOSIT' THEN amount ELSE 0 END) as total_deposit, " +
                        "SUM(CASE WHEN type='WITHDRAW' THEN amount ELSE 0 END) as total_withdraw " +
                        "FROM transactions WHERE acc_no = ?";
        PreparedStatement pstSum = con.prepareStatement(sumSql);
        pstSum.setLong(1, acc_no);
        ResultSet rsSum = pstSum.executeQuery();
        double totalDeposit = 0, totalWithdraw = 0;
        if (rsSum.next()) {
            totalDeposit = rsSum.getDouble("total_deposit");
            totalWithdraw = rsSum.getDouble("total_withdraw");
        }
        double openingBalance = currentBalance - (totalDeposit - totalWithdraw);

        // fetch all transactions ascending
        String sql = "SELECT id, type, amount, date_time FROM transactions WHERE acc_no = ? ORDER BY id ASC";
        pst = con.prepareStatement(sql);
        pst.setLong(1, acc_no);
        ResultSet rs = pst.executeQuery();

        System.out.println("\n-------------------- PASSBOOK --------------------");
        System.out.printf("Account: %d\n", acc_no);
        System.out.printf("Opening Balance: ₹%.2f\n", openingBalance);
        System.out.println("--------------------------------------------------");
        System.out.printf("%-20s %-12s %-12s %-12s\n", "DATE_TIME", "TYPE", "AMOUNT", "RUNNING_BAL");
        System.out.println("--------------------------------------------------");

        double running = openingBalance;
        boolean any = false;
        while (rs.next()) {
            any = true;
            String type = rs.getString("type");
            double amt = rs.getDouble("amount");
            Timestamp dt = rs.getTimestamp("date_time");
            if ("DEPOSIT".equalsIgnoreCase(type)) running += amt;
            else running -= amt;
            System.out.printf("%-20s %-12s ₹%-10.2f ₹%-10.2f\n", dt.toString(), type, amt, running);
        }
        if (!any) System.out.println("No transactions found!");
        System.out.println("--------------------------------------------------");
        System.out.printf("Current Balance: ₹%.2f\n\n", currentBalance);
    }
}
