import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Transaction {

    private static final String FILE_PATH = "transactions.txt";
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public enum Type { CREDIT, DEBIT }

    public static void log(Type type, String description, double amount, double balanceAfter) {
        String timestamp = LocalDateTime.now().format(FMT);
        String line = String.format("%s | %-6s | %-20s | %10.2f | %10.2f",
                timestamp, type, description, amount, balanceAfter);
        try (FileWriter fw = new FileWriter(FILE_PATH, true)) {
            fw.write(line + "\n");
        } catch (IOException e) {
            System.err.println("Failed to log transaction: " + e.getMessage());
        }
    }

    public static List<String> getLastN(int n) {
        List<String> allLines = new ArrayList<>();
        File file = new File(FILE_PATH);
        if (!file.exists()) return allLines;
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) allLines.add(line);
            }
        } catch (IOException e) {
            System.err.println("Failed to read transactions: " + e.getMessage());
        }
        int from = Math.max(0, allLines.size() - n);
        return allLines.subList(from, allLines.size());
    }
}