import javax.swing.*;
import java.awt.*;
import java.util.List;

public class OperationPanel extends JPanel {

    public enum OperationMode { BALANCE, WITHDRAW, DEPOSIT, STATEMENT }

    private final Account       account;
    private final ATMInterface  atm;
    private final OperationMode mode;
    private JTextField amtField;

    public OperationPanel(Account account, ATMInterface atm, OperationMode mode) {
        this.account = account;
        this.atm     = atm;
        this.mode    = mode;

        setLayout(new BorderLayout());
        setBackground(new Color(10, 15, 28));

        add(buildHeader(),    BorderLayout.NORTH);
        add(buildContent(),   BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
    }

    private JLabel buildHeader() {
        JLabel h = new JLabel("  SECUREBANK ATM", SwingConstants.LEFT);
        h.setFont(new Font("Monospaced", Font.BOLD, 18));
        h.setForeground(new Color(125, 211, 252));
        h.setBackground(new Color(13, 33, 55));
        h.setOpaque(true);
        h.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        return h;
    }

    private JPanel buildContent() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(17, 24, 39));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(30, 58, 95), 1),
                BorderFactory.createEmptyBorder(26, 36, 26, 36)));

        switch (mode) {
            case BALANCE   -> buildBalance(card);
            case WITHDRAW  -> buildWithdraw(card);
            case DEPOSIT   -> buildDeposit(card);
            case STATEMENT -> buildStatement(card);
        }

        card.add(Box.createVerticalStrut(16));
        JButton back = styledBtn("← BACK TO MAIN MENU", new Color(71, 85, 105));
        back.addActionListener(e -> atm.showMenu());
        back.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(back);

        return card;
    }

    private void buildBalance(JPanel p) {
        addBadge(p, "account balance");
        addTitle(p, "Available Balance");
        addSep(p);
        addSmallLabel(p, "TOTAL BALANCE");

        JLabel balLabel = new JLabel(String.format("Rs. %.2f", account.getBalance()));
        balLabel.setFont(new Font("Monospaced", Font.BOLD, 30));
        balLabel.setForeground(new Color(14, 165, 233));
        balLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(balLabel);

        addSmallLabel(p, "Account: " + account.getAccountNumber());
    }

    private void buildWithdraw(JPanel p) {
        addBadge(p, "cash withdrawal");
        addTitle(p, "Withdraw Cash");
        addSmallLabel(p, "Available: Rs. " + String.format("%.2f", account.getBalance()));
        addSep(p);

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        chips.setOpaque(false);
        int[] quick = {500, 1000, 2000, 5000, 10000};
        for (int amt : quick) {
            JButton chip = chipBtn("Rs." + (amt >= 1000 ? (amt / 1000) + "K" : amt));
            chip.addActionListener(e -> amtField.setText(String.valueOf(amt)));
            chips.add(chip);
        }
        chips.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(chips);
        p.add(Box.createVerticalStrut(10));

        addFieldLabel(p, "Amount (Rs.)");
        amtField = styledField();
        p.add(amtField);
        p.add(Box.createVerticalStrut(10));

        JButton doIt = styledBtn("WITHDRAW", new Color(14, 165, 233));
        doIt.addActionListener(e -> doWithdraw());
        doIt.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(doIt);
    }

    private void doWithdraw() {
        try {
            double amt = Double.parseDouble(amtField.getText().trim());
            if (account.withdraw(amt)) {
                Transaction.log(Transaction.Type.DEBIT, "Cash Withdrawal", amt, account.getBalance());
                atm.showMenuWithMessage("Withdrawn Rs." + (long)amt + " successfully.", true);
            } else {
                showError(amt > account.getBalance()
                        ? "Insufficient balance."
                        : "Amount must be a positive multiple of Rs. 100.");
            }
        } catch (NumberFormatException ex) {
            showError("Please enter a valid numeric amount.");
        }
    }

    private void buildDeposit(JPanel p) {
        addBadge(p, "cash deposit");
        addTitle(p, "Deposit Cash");
        addSmallLabel(p, "Current Balance: Rs. " + String.format("%.2f", account.getBalance()));
        addSep(p);

        addFieldLabel(p, "Amount (Rs.)");
        amtField = styledField();
        p.add(amtField);
        p.add(Box.createVerticalStrut(10));

        JButton doIt = styledBtn("DEPOSIT", new Color(52, 211, 153));
        doIt.addActionListener(e -> doDeposit());
        doIt.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(doIt);
    }

    private void doDeposit() {
        try {
            double amt = Double.parseDouble(amtField.getText().trim());
            if (account.deposit(amt)) {
                Transaction.log(Transaction.Type.CREDIT, "Cash Deposit", amt, account.getBalance());
                atm.showMenuWithMessage("Deposited Rs." + (long)amt + " successfully.", true);
            } else {
                showError("Amount must be between Rs. 1 and Rs. 2,00,000.");
            }
        } catch (NumberFormatException ex) {
            showError("Please enter a valid numeric amount.");
        }
    }

    private void buildStatement(JPanel p) {
        addBadge(p, "mini statement");
        addTitle(p, "Last 5 Transactions");
        addSep(p);

        List<String> txns = Transaction.getLastN(5);
        if (txns.isEmpty()) {
            JLabel none = new JLabel("No transactions recorded yet.", SwingConstants.CENTER);
            none.setFont(new Font("Monospaced", Font.PLAIN, 11));
            none.setForeground(new Color(51, 65, 85));
            none.setAlignmentX(Component.CENTER_ALIGNMENT);
            p.add(none);
        } else {
            for (String line : txns) {
                boolean isCredit = line.contains("CREDIT");
                JLabel row = new JLabel("<html><code>" + line + "</code></html>");
                row.setFont(new Font("Monospaced", Font.PLAIN, 9));
                row.setForeground(isCredit ? new Color(52, 211, 153) : new Color(248, 113, 113));
                row.setAlignmentX(Component.CENTER_ALIGNMENT);
                p.add(row);
                p.add(Box.createVerticalStrut(2));
            }
        }

        addSep(p);
        JLabel balRow = new JLabel("Balance: Rs. " + String.format("%.2f", account.getBalance()),
                SwingConstants.CENTER);
        balRow.setFont(new Font("Monospaced", Font.BOLD, 12));
        balRow.setForeground(new Color(14, 165, 233));
        balRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(balRow);
    }

    private JLabel buildStatusBar() {
        String text = switch (mode) {
            case BALANCE   -> "CURRENT BALANCE";
            case WITHDRAW  -> "ENTER WITHDRAWAL AMOUNT";
            case DEPOSIT   -> "ENTER DEPOSIT AMOUNT";
            case STATEMENT -> "MINI STATEMENT";
        };
        JLabel s = new JLabel("  " + text);
        s.setFont(new Font("Monospaced", Font.PLAIN, 10));
        s.setForeground(new Color(51, 65, 85));
        s.setBackground(new Color(6, 13, 26));
        s.setOpaque(true);
        s.setBorder(BorderFactory.createEmptyBorder(7, 0, 7, 0));
        return s;
    }

    // ── UI Helpers ──────────────────────────────────────────────
    private void addBadge(JPanel p, String text) {
        JLabel l = new JLabel("[" + text.toUpperCase() + "]", SwingConstants.CENTER);
        l.setFont(new Font("Monospaced", Font.PLAIN, 9));
        l.setForeground(new Color(14, 165, 233));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(l);
        p.add(Box.createVerticalStrut(6));
    }

    private void addTitle(JPanel p, String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("Monospaced", Font.BOLD, 20));
        l.setForeground(Color.WHITE);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(l);
        p.add(Box.createVerticalStrut(4));
    }

    private void addSmallLabel(JPanel p, String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("Monospaced", Font.PLAIN, 10));
        l.setForeground(new Color(71, 85, 105));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(l);
        p.add(Box.createVerticalStrut(4));
    }

    private void addFieldLabel(JPanel p, String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Monospaced", Font.PLAIN, 10));
        l.setForeground(new Color(71, 85, 105));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l);
        p.add(Box.createVerticalStrut(3));
    }

    private void addSep(JPanel p) {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(30, 58, 95));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        p.add(sep);
        p.add(Box.createVerticalStrut(10));
    }

    private JTextField styledField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Monospaced", Font.BOLD, 16));
        f.setBackground(new Color(10, 22, 40));
        f.setForeground(new Color(125, 211, 252));
        f.setCaretColor(new Color(125, 211, 252));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(30, 58, 95), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        f.setAlignmentX(Component.CENTER_ALIGNMENT);
        return f;
    }

    private JButton styledBtn(String label, Color fg) {
        JButton b = new JButton(label);
        b.setFont(new Font("Monospaced", Font.BOLD, 12));
        b.setBackground(new Color(13, 33, 55));
        b.setForeground(fg);
        b.setBorder(BorderFactory.createLineBorder(new Color(30, 58, 95), 1));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return b;
    }

    private JButton chipBtn(String label) {
        JButton b = new JButton(label);
        b.setFont(new Font("Monospaced", Font.PLAIN, 10));
        b.setBackground(new Color(13, 33, 55));
        b.setForeground(new Color(71, 85, 105));
        b.setBorder(BorderFactory.createLineBorder(new Color(30, 58, 95), 1));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}