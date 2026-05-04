import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {

    private final Account      account;
    private final ATMInterface atm;
    private final JPasswordField pinField;
    private final JLabel         msgLabel;

    public LoginPanel(Account account, ATMInterface atm) {
        this.account = account;
        this.atm     = atm;

        setLayout(new BorderLayout());
        setBackground(new Color(10, 15, 28));

        // Header
        JLabel header = new JLabel("  SECUREBANK ATM", SwingConstants.LEFT);
        header.setFont(new Font("Monospaced", Font.BOLD, 18));
        header.setForeground(new Color(125, 211, 252));
        header.setBackground(new Color(13, 33, 55));
        header.setOpaque(true);
        header.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        add(header, BorderLayout.NORTH);

        // Center card
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(new Color(17, 24, 39));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(30, 58, 95), 1),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);

        JLabel title = new JLabel("Welcome", SwingConstants.CENTER);
        title.setFont(new Font("Monospaced", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        gbc.gridy = 0;
        card.add(title, gbc);

        JLabel sub = new JLabel("Enter your 4-digit PIN", SwingConstants.CENTER);
        sub.setFont(new Font("Monospaced", Font.PLAIN, 12));
        sub.setForeground(new Color(100, 116, 139));
        gbc.gridy = 1;
        card.add(sub, gbc);

        pinField = new JPasswordField(10);
        pinField.setFont(new Font("Monospaced", Font.BOLD, 20));
        pinField.setHorizontalAlignment(JTextField.CENTER);
        pinField.setBackground(new Color(10, 22, 40));
        pinField.setForeground(new Color(125, 211, 252));
        pinField.setCaretColor(new Color(125, 211, 252));
        pinField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(30, 58, 95), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        pinField.setEchoChar('\u2022');
        gbc.gridy = 2; gbc.insets = new Insets(14, 0, 6, 0);
        card.add(pinField, gbc);
        gbc.insets = new Insets(6, 0, 6, 0);

        msgLabel = new JLabel("", SwingConstants.CENTER);
        msgLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
        msgLabel.setForeground(new Color(248, 113, 113));
        gbc.gridy = 3;
        card.add(msgLabel, gbc);

        JPanel keypad = buildKeypad();
        gbc.gridy = 4; gbc.insets = new Insets(14, 0, 0, 0);
        card.add(keypad, gbc);

        pinField.addActionListener(e -> submitPin());
        add(card, BorderLayout.CENTER);

        // Status bar
        JLabel status = new JLabel("  INSERT CARD OR ENTER PIN TO BEGIN");
        status.setFont(new Font("Monospaced", Font.PLAIN, 10));
        status.setForeground(new Color(51, 65, 85));
        status.setBackground(new Color(6, 13, 26));
        status.setOpaque(true);
        status.setBorder(BorderFactory.createEmptyBorder(7, 0, 7, 0));
        add(status, BorderLayout.SOUTH);
    }

    private JPanel buildKeypad() {
        JPanel p = new JPanel(new GridLayout(4, 3, 6, 6));
        p.setOpaque(false);
        String[] keys = {"1","2","3","4","5","6","7","8","9","CLR","0","ENT"};
        for (String k : keys) {
            JButton btn = makeKey(k);
            btn.addActionListener(e -> handleKey(k));
            p.add(btn);
        }
        return p;
    }

    private JButton makeKey(String label) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("Monospaced", Font.BOLD, 14));
        btn.setBackground(new Color(13, 33, 55));
        btn.setForeground(
            label.equals("CLR") ? new Color(248, 113, 113) :
            label.equals("ENT") ? new Color(34, 211, 238) :
            new Color(148, 163, 184));
        btn.setBorder(BorderFactory.createLineBorder(new Color(30, 58, 95), 1));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void handleKey(String key) {
        String cur = new String(pinField.getPassword());
        if (key.equals("CLR")) {
            if (!cur.isEmpty()) pinField.setText(cur.substring(0, cur.length() - 1));
        } else if (key.equals("ENT")) {
            submitPin();
        } else if (cur.length() < 4) {
            pinField.setText(cur + key);
            if (cur.length() + 1 == 4) submitPin();
        }
    }

    private void submitPin() {
        String entered = new String(pinField.getPassword());
        if (account.verifyPin(entered)) {
            msgLabel.setText("");
            pinField.setText("");
            atm.showMenu();
        } else {
            msgLabel.setText("Incorrect PIN. Please try again.");
            pinField.setText("");
        }
    }
}