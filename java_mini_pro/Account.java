import java.io.*;

public class Account {

    private static final String FILE_PATH = "account.txt";

    private String accountNumber;
    private String holderName;
    private String pin;
    private double balance;

    public Account() {
        loadFromFile();
    }

    private void loadFromFile() {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            accountNumber = "XXXX-XXXX-4821";
            holderName    = "sushant PATIL";
            pin           = "1250";
            balance       = 25000.00;
            saveToFile();
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            accountNumber = reader.readLine();
            holderName    = reader.readLine();
            pin           = reader.readLine();
            balance       = Double.parseDouble(reader.readLine());
        } catch (IOException | NumberFormatException e) {
            System.err.println("Failed to load account: " + e.getMessage());
        }
    }

    public void saveToFile() {
        try (FileWriter writer = new FileWriter(FILE_PATH)) {
            writer.write(accountNumber + "\n");
            writer.write(holderName    + "\n");
            writer.write(pin           + "\n");
            writer.write(balance       + "\n");
        } catch (IOException e) {
            System.err.println("Failed to save account: " + e.getMessage());
        }
    }

    public boolean verifyPin(String inputPin) {
        return this.pin.equals(inputPin);
    }

    public boolean deposit(double amount) {
        if (amount <= 0 || amount > 200000) return false;
        balance += amount;
        saveToFile();
        return true;
    }

    public boolean withdraw(double amount) {
        if (amount <= 0 || amount > balance) return false;
        if (amount % 100 != 0)              return false;
        balance -= amount;
        saveToFile();
        return true;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getHolderName()    { return holderName; }
    public double getBalance()       { return balance; }
}