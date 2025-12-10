public class BankAccount {

    long acc_no;
    String name;
    long contact;
    String address;
    double balance;

    public BankAccount(long acc_no, String name, long contact, String address, double balance){
        this.acc_no = acc_no;
        this.name = name;
        this.contact = contact;
        this.address = address;
        this.balance = balance;
    }

    public void deposit(double amount){
        balance += amount;
    }

    public boolean withdraw(double amount){
        if (amount <= balance){
            balance -= amount;
            return true;
        }
        return false;
    }
}
