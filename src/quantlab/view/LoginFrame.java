package quantlab.view;

import quantlab.controller.BacktestController;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;

public class LoginFrame extends JFrame {
    private final BacktestController controller;
    private final JTextField usernameField;
    private final JPasswordField passwordField;

    public LoginFrame(BacktestController controller) {
        this.controller = controller;

        setTitle("QuantLab Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(760, 480);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UiTheme.SIDEBAR_BG);
        setLayout(new GridBagLayout());

        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(34, 36, 34, 36));
        card.setPreferredSize(new Dimension(380, 290));

        JLabel title = new JLabel("QuantLab Login");
        title.setFont(UiTheme.FONT_TITLE);
        title.setForeground(UiTheme.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(UiTheme.FONT_LABEL);
        userLabel.setForeground(UiTheme.TEXT_MUTED);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField = new JTextField();
        usernameField.setFont(UiTheme.FONT_BODY);
        usernameField.setBorder(UiTheme.inputBorder());
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(UiTheme.FONT_LABEL);
        passLabel.setForeground(UiTheme.TEXT_MUTED);
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new JPasswordField();
        passwordField.setFont(UiTheme.FONT_BODY);
        passwordField.setBorder(UiTheme.inputBorder());
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton loginButton = UiTheme.primaryButton("Log in");
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.addActionListener(e -> handleLogin());

        card.add(title);
        card.add(Box.createVerticalStrut(18));
        card.add(userLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(14));
        card.add(passLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(20));
        card.add(loginButton);

        add(card);
        getRootPane().setDefaultButton(loginButton);
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (!controller.authenticate(username, password)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter both a username and a password to continue.",
                    "Login Validation",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        MainFrame mainFrame = new MainFrame(controller);
        mainFrame.setVisible(true);
        dispose();
    }
}