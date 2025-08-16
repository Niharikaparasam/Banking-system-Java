import java.io.Serializable;

public class BankAccount implements Serializable {
    private String accNum;
    private String holderName;
    private String pin;
    private double balance;

    public BankAccount(String accNum, String holderName, String pin, double balance) {
        this.accNum = accNum;
        this.holderName = holderName;
        this.pin = pin;
        this.balance = balance;
    }

    public String getAccNum() { return accNum; }
    public String getHolderName() { return holderName; }
    public double getBalance() { return balance; }

    public boolean checkPin(String enteredPin) {
        return pin.equals(enteredPin);
    }

    public void deposit(double amount) {
        balance += amount;
    }

    public boolean withdraw(double amount) {
        if (balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }

    public boolean transfer(BankAccount receiver, double amount) {
        if (withdraw(amount)) {
            receiver.deposit(amount);
            return true;
        }
        return false;
    }
}
