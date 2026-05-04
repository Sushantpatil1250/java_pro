import javax.swing.*;
import java.awt.*;

public class ATMInterface extends JFrame {

    private static final String SCREEN_LOGIN     = "LOGIN";
    private static final String SCREEN_MENU      = "MENU";
    private static final String SCREEN_BALANCE   = "BALANCE";
    private static final String SCREEN_WITHDRAW  = "WITHDRAW";
    private static final String SCREEN_DEPOSIT   = "DEPOSIT";
    private static final String SCREEN_STATEMENT = "STATEMENT";

    private final CardLayout cardLayout;
    private final JPanel     cardPanel;
    private final Account    account;

    private LoginPanel loginPanel;
    private MenuPanel  menuPanel;

    public ATMInterface() {
        account    = new Account();
        cardLayout = new CardLayout();
        cardPanel  = new JPanel(cardLayout);
        buildUI();
        showLogin();
    }

    private void buildUI() {
        setTitle("SecureBank ATM");
        setSize(420, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        loginPanel = new LoginPanel(account, this);
        menuPanel  = new MenuPanel(account, this);

        cardPanel.add(loginPanel, SCREEN_LOGIN);
        cardPanel.add(menuPanel,  SCREEN_MENU);

        getContentPane().add(cardPanel);
    }

    public void showLogin() {
        cardLayout.show(cardPanel, SCREEN_LOGIN);
    }

    public void showMenu() {
        menuPanel.clearMessage();
        cardLayout.show(cardPanel, SCREEN_MENU);
    }

    public void showMenuWithMessage(String msg, boolean success) {
        menuPanel.setMessage(msg, success);
        cardLayout.show(cardPanel, SCREEN_MENU);
    }

    public void showBalance() {
        replaceOperationPanel(OperationPanel.OperationMode.BALANCE, SCREEN_BALANCE);
    }

    public void showWithdraw() {
        replaceOperationPanel(OperationPanel.OperationMode.WITHDRAW, SCREEN_WITHDRAW);
    }

    public void showDeposit() {
        replaceOperationPanel(OperationPanel.OperationMode.DEPOSIT, SCREEN_DEPOSIT);
    }

    public void showStatement() {
        replaceOperationPanel(OperationPanel.OperationMode.STATEMENT, SCREEN_STATEMENT);
    }

    private void replaceOperationPanel(OperationPanel.OperationMode mode, String name) {
        for (Component c : cardPanel.getComponents()) {
            if (name.equals(((JPanel) c).getName())) {
                cardPanel.remove(c);
                break;
            }
        }
        OperationPanel panel = new OperationPanel(account, this, mode);
        panel.setName(name);
        cardPanel.add(panel, name);
        cardLayout.show(cardPanel, name);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            ATMInterface atm = new ATMInterface();
            atm.setVisible(true);
        });
    }
}