import javax.swing.*;
import java.awt.*;

public class MenuPanel extends JPanel {

    private final Account      account;
    private final ATMInterface atm;
    private final JLabel       msgLabel;

    public MenuPanel(Account account, ATMInterface atm) {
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

        // Center
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(new Color(17, 24, 39));
        center.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(30, 58, 95), 1),
                BorderFactory.createEmptyBorder(24, 36, 24, 36)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);

        JLabel nameLabel = new JLabel(account.getHolderName(), SwingConstants.CENTER);
        nameLabel.setFont(new Font("Monospaced", Font.BOLD, 17));
        nameLabel.setForeground(Color.WHITE);
        gbc.gridy = 0;
        center.add(nameLabel, gbc);

        JLabel acctLabel = new JLabel(account.getAccountNumber(), SwingConstants.CENTER);
        acctLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
        acctLabel.setForeground(new Color(51, 65, 85));
        gbc.gridy = 1;
        center.add(acctLabel, gbc);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(30, 58, 95));
        gbc.gridy = 2; gbc.insets = new Insets(10, 0, 10, 0);
        center.add(sep, gbc);
        gbc.insets = new Insets(4, 0, 4, 0);

        msgLabel = new JLabel("", SwingConstants.CENTER);
        msgLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
        msgLabel.setForeground(new Color(34, 211, 238));
        gbc.gridy = 3;
        center.add(msgLabel, gbc);

        JPanel grid = new JPanel(new GridLayout(3, 2, 8, 8));
        grid.setOpaque(false);

        grid.add(makeMenuBtn("Balance",   "Check Balance",  false, e -> atm.showBalance()));
        grid.add(makeMenuBtn("Withdraw",  "Withdraw Cash",  false, e -> atm.showWithdraw()));
        grid.add(makeMenuBtn("Deposit",   "Deposit Cash",   false, e -> atm.showDeposit()));
        grid.add(makeMenuBtn("Statement", "Mini Statement", false, e -> atm.showStatement()));
        grid.add(makeMenuBtn("Logout",    "Exit / Logout",  true,  e -> atm.showLogin()));
        grid.add(new JLabel());

        gbc.gridy = 4; gbc.insets = new Insets(14, 0, 0, 0);
        center.add(grid, gbc);
        add(center, BorderLayout.CENTER);

        // Status bar
        JLabel status = new JLabel("  SELECT A TRANSACTION");
        status.setFont(new Font("Monospaced", Font.PLAIN, 10));
        status.setForeground(new Color(51, 65, 85));
        status.setBackground(new Color(6, 13, 26));
        status.setOpaque(true);
        status.setBorder(BorderFactory.createEmptyBorder(7, 0, 7, 0));
        add(status, BorderLayout.SOUTH);
    }

    private JButton makeMenuBtn(String icon, String label, boolean exit,
                                java.awt.event.ActionListener al) {
        JButton btn = new JButton("<html><center>" + icon + "<br>" + label + "</center></html>");
        btn.setFont(new Font("Monospaced", Font.PLAIN, 12));
        btn.setBackground(new Color(13, 33, 55));
        btn.setForeground(exit ? new Color(248, 113, 113) : new Color(148, 163, 184));
        btn.setBorder(BorderFactory.createLineBorder(new Color(30, 58, 95), 1));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 64));
        btn.addActionListener(al);
        return btn;
    }

    public void setMessage(String msg, boolean isSuccess) {
        msgLabel.setForeground(isSuccess
                ? new Color(34, 211, 238)
                : new Color(248, 113, 113));
        msgLabel.setText(msg);
    }

    public void clearMessage() {
        msgLabel.setText("");
    }
}