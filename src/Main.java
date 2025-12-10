import java.util.Scanner;

public class Main {

    public static boolean isValidacno(String acc_no) {
        return acc_no.matches("\\d{15}");
    }

    public static boolean isValidName(String name) {
        return name.matches("[A-Za-z ]+");
    }

    public static boolean isValidContact(String contact) {
        return contact.matches("\\d{10}");
    }

    public static boolean isValidAmount(double amount) {
        return amount >= 1 && amount <= 10000000; // transfer/deposit limits handled elsewhere
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        Bank sbi = new Bank();

        while (true) {

            System.out.println("===========================================");
            System.out.println("              BANKING SYSTEM               ");
            System.out.println("===========================================");
            System.out.println("1) New Registration");
            System.out.println("2) Deposit Money");
            System.out.println("3) Withdraw Money");
            System.out.println("4) Check Balance");
            System.out.println("5) Close Account");
            System.out.println("6) Update Account Details");
            System.out.println("7) Mini Statement (Last 5)");
            System.out.println("8) Full Statement / Passbook");
            System.out.println("9) Transfer Money");
            System.out.println("10) Change PIN");
            System.out.println("11) Recover PIN (by contact)");
            System.out.println("12) Exit");
            System.out.println("-------------------------------------------");
            System.out.print("Enter your choice: ");

            int choice;
            try {
                choice = sc.nextInt();
            } catch (Exception e) {
                sc.nextLine();
                System.out.println("Invalid input!");
                continue;
            }

            try {

                switch (choice) {

                    // ------------------------ REGISTRATION ------------------------ //
                    case 1:
                        System.out.print("Enter 15-digit Account Number: ");
                        String acnoStr = sc.next();
                        if (!isValidacno(acnoStr)) {
                            System.out.println("Invalid Account Number!");
                            break;
                        }
                        long acc_no = Long.parseLong(acnoStr);
                        sc.nextLine();

                        System.out.print("Enter Name: ");
                        String name = sc.nextLine();
                        if (!isValidName(name)) {
                            System.out.println("Invalid Name!");
                            break;
                        }

                        System.out.print("Enter Contact Number: ");
                        String contactStr = sc.next();
                        if (!isValidContact(contactStr)) {
                            System.out.println("Invalid contact number!");
                            break;
                        }
                        long contact = Long.parseLong(contactStr);
                        sc.nextLine();

                        System.out.print("Enter Address: ");
                        String address = sc.nextLine();

                        // ACCOUNT TYPE
                        System.out.println("Select Account Type:");
                        System.out.println("1) Zero Balance Account (₹0)");
                        System.out.println("2) Savings Account (₹5000)");
                        System.out.println("3) Current Account (₹25000)");
                        System.out.println("4) Premium Savings (₹50000)");
                        System.out.print("Enter choice: ");
                        int type = sc.nextInt();
                        double balance = 0;
                        switch (type) {
                            case 1: balance = 0; break;
                            case 2: balance = 5000; break;
                            case 3: balance = 25000; break;
                            case 4: balance = 50000; break;
                            default:
                                System.out.println("Invalid account type!");
                                break;
                        }
                        if (type < 1 || type > 4) break;

                        // PIN
                        System.out.print("Set 4-digit PIN: ");
                        String pin = sc.next();
                        if (!pin.matches("\\d{4}")) {
                            System.out.println("PIN must be 4 digits!");
                            break;
                        }

                        sbi.newRegistration(acc_no, name, contact, address, balance, pin);
                        System.out.println("Account created with Opening Balance: ₹" + balance);
                        break;

                    // ------------------------ DEPOSIT ------------------------ //
                    case 2:
                        System.out.print("Enter Account Number: ");
                        acc_no = sc.nextLong();
                        System.out.print("Enter PIN: ");
                        String dpin = sc.next();
                        if (!sbi.verifyPIN(acc_no, dpin)) {
                            System.out.println("Incorrect PIN!");
                            break;
                        }
                        System.out.print("Enter Amount to Deposit (min ₹500, max ₹5,00,000): ");
                        double damt = sc.nextDouble();
                        if (damt < 500 || damt > 500000) {
                            System.out.println("Deposit must be between ₹500 and ₹5,00,000!");
                            break;
                        }
                        sbi.depositMoney(acc_no, damt);
                        break;

                    // ------------------------ WITHDRAW ------------------------ //
                    case 3:
                        System.out.print("Enter Account Number: ");
                        acc_no = sc.nextLong();
                        System.out.print("Enter PIN: ");
                        String wpin = sc.next();
                        if (!sbi.verifyPIN(acc_no, wpin)) {
                            System.out.println("Incorrect PIN!");
                            break;
                        }
                        System.out.print("Enter Amount to Withdraw: ");
                        double wamt = sc.nextDouble();
                        if (wamt <= 0) {
                            System.out.println("Amount must be > 0!");
                            break;
                        }
                        sbi.withdrawMoney(acc_no, wamt);
                        break;

                    // ------------------------ CHECK BALANCE ------------------------ //
                    case 4:
                        System.out.print("Enter Account Number: ");
                        acc_no = sc.nextLong();
                        System.out.print("Enter PIN: ");
                        String cpin = sc.next();
                        if (!sbi.verifyPIN(acc_no, cpin)) {
                            System.out.println("Incorrect PIN!");
                            break;
                        }
                        double bal = sbi.checkBalance(acc_no);
                        if (bal == -1) System.out.println("Account not found!");
                        else System.out.println("Balance: ₹" + bal);
                        break;

                    // ------------------------ CLOSE ACCOUNT ------------------------ //
                    case 5:
                        System.out.print("Enter Account Number: ");
                        acc_no = sc.nextLong();
                        System.out.print("Enter PIN: ");
                        String clpin = sc.next();
                        if (!sbi.verifyPIN(acc_no, clpin)) {
                            System.out.println("Incorrect PIN!");
                            break;
                        }
                        sbi.closeAccount(acc_no);
                        break;

                    // ------------------------ UPDATE DETAILS ------------------------ //
                    case 6:
                        System.out.print("Enter Account Number: ");
                        acc_no = sc.nextLong();
                        sc.nextLine();
                        System.out.println("1) Update Contact");
                        System.out.println("2) Update Address");
                        int u = sc.nextInt();
                        sc.nextLine();
                        if (u == 1) {
                            System.out.print("Enter new Contact: ");
                            String nc = sc.next();
                            if (!isValidContact(nc)) {
                                System.out.println("Invalid contact!");
                                break;
                            }
                            sbi.updateContact(acc_no, Long.parseLong(nc));
                        } else if (u == 2) {
                            System.out.print("Enter new Address: ");
                            String na = sc.nextLine();
                            sbi.updateAddress(acc_no, na);
                        } else {
                            System.out.println("Invalid choice!");
                        }
                        break;

                    // ------------------------ MINI STATEMENT ------------------------ //
                    case 7:
                        System.out.print("Enter Account Number: ");
                        acc_no = sc.nextLong();
                        sbi.miniStatement(acc_no);
                        break;

                    // ------------------------ FULL STATEMENT / PASSBOOK ------------------------ //
                    case 8:
                        System.out.print("Enter Account Number: ");
                        acc_no = sc.nextLong();
                        sbi.fullStatement(acc_no);
                        break;

                    // ------------------------ TRANSFER MONEY ------------------------ //
                    case 9:
                        System.out.print("Enter YOUR Account Number: ");
                        long from = sc.nextLong();
                        System.out.print("Enter PIN: ");
                        String tpin = sc.next();
                        if (!sbi.verifyPIN(from, tpin)) {
                            System.out.println("Incorrect PIN!");
                            break;
                        }
                        System.out.print("Enter RECEIVER Account Number: ");
                        long to = sc.nextLong();
                        System.out.print("Enter Amount to TRANSFER: ");
                        double tamt = sc.nextDouble();
                        if (tamt <= 0) {
                            System.out.println("Amount must be > 0!");
                            break;
                        }
                        sbi.transferMoney(from, to, tamt);
                        break;

                    // ------------------------ CHANGE PIN ------------------------ //
                    case 10:
                        System.out.print("Enter Account Number: ");
                        acc_no = sc.nextLong();
                        System.out.print("Enter OLD PIN: ");
                        String oldPin = sc.next();
                        System.out.print("Enter NEW PIN (4 digits): ");
                        String newPin = sc.next();
                        if (!newPin.matches("\\d{4}")) {
                            System.out.println("New PIN must be 4 digits!");
                            break;
                        }
                        sbi.changePIN(acc_no, oldPin, newPin);
                        break;

                    // ------------------------ RECOVER PIN ------------------------ //
                    case 11:
                        System.out.print("Enter Account Number: ");
                        acc_no = sc.nextLong();
                        System.out.print("Enter registered CONTACT number: ");
                        long regContact = sc.nextLong();
                        System.out.print("Enter NEW PIN (4 digits): ");
                        String recoverPin = sc.next();
                        if (!recoverPin.matches("\\d{4}")) {
                            System.out.println("PIN must be 4 digits!");
                            break;
                        }
                        sbi.recoverPIN(acc_no, regContact, recoverPin);
                        break;

                    // ------------------------ EXIT ------------------------ //
                    case 12:
                        System.out.println("Goodbye!");
                        return;

                    default:
                        System.out.println("Invalid choice!");
                }

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }

            System.out.println("-------------------------------------------");
            System.out.println("Press ENTER to continue...");
            try { System.in.read(); } catch (Exception e) {}
        }
    }
}