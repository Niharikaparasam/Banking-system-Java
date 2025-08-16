import java.io.*;
import java.util.*;

public class BankDatabase {
    private static Map<String, BankAccount> accounts = new HashMap<>();
    private static final String FILE_NAME = "accounts.dat";

    @SuppressWarnings("unchecked")
    public static void loadAccounts() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            accounts = (Map<String, BankAccount>) ois.readObject();
        } catch (Exception e) {
            accounts = new HashMap<>();
        }
    }

    public static void saveAccounts() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(accounts);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void createAccount(String accNum, String name, String pin, double balance) {
        accounts.put(accNum, new BankAccount(accNum, name, pin, balance));
        saveAccounts();
    }

    public static BankAccount getAccount(String accNum) {
        return accounts.get(accNum);
    }
}
