package GUI;

import Persistence.ConfigManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class LoginFrame extends JFrame {
    JTextField loginField;
    JPasswordField passField;
    JButton loginButton;

    // ----------------------------------------- Авторизация
    public LoginFrame() {
        super("Авторизация");
        setSize(350, 200);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(Theme.BG_COLOR);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Авторизация", SwingConstants.CENTER);
        title.setFont(Theme.HEADER_FONT);
        title.setBorder(new EmptyBorder(10, 0, 0, 0));
        add(title, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridLayout(2, 1, 5, 10));
        fieldsPanel.setBackground(Theme.BG_COLOR);
        fieldsPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JPanel loginPanel = new JPanel(new BorderLayout(10, 0));
        loginPanel.setBackground(Theme.BG_COLOR);
        JLabel loginLabel = new JLabel("Логин:");
        loginLabel.setPreferredSize(new Dimension(60, 25));
        loginField = new JTextField();
        loginPanel.add(loginLabel, BorderLayout.WEST);
        loginPanel.add(loginField, BorderLayout.CENTER);

        JPanel passPanel = new JPanel(new BorderLayout(10, 0));
        passPanel.setBackground(Theme.BG_COLOR);
        JLabel passLabel = new JLabel("Пароль:");
        passLabel.setPreferredSize(new Dimension(60, 25));
        passField = new JPasswordField();
        passPanel.add(passLabel, BorderLayout.WEST);
        passPanel.add(passField, BorderLayout.CENTER);

        fieldsPanel.add(loginPanel);
        fieldsPanel.add(passPanel);
        add(fieldsPanel, BorderLayout.CENTER);

        loginButton = new JButton("Войти");
        loginButton.setFocusPainted(false);
        loginButton.setFont(Theme.MAIN_FONT);

        JPanel btnPanel = new JPanel(new BorderLayout());
        btnPanel.setBackground(Theme.BG_COLOR);
        btnPanel.setBorder(new EmptyBorder(0, 20, 15, 20));
        btnPanel.add(loginButton, BorderLayout.CENTER);

        add(btnPanel, BorderLayout.SOUTH);

        loginButton.addActionListener(e -> performLogin());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                App.logger.log("Приложение закрыто из окна авторизации.");
            }
        });

        setVisible(true);
    }

    private void performLogin() {
        String login = loginField.getText();
        String pass = new String(passField.getPassword());

        ConfigManager.User user = App.configManager.authenticate(login, pass);

        if (user != null) {
            App.logger.log("Успешный вход пользователя: " + user.getUsername() + " [Группа: " + user.getUserGroup() + "]");
            new MainMenuFrame(user);
            dispose();
        } else {
            App.logger.log("Неудачная попытка входа. Логин: " + login);
            JOptionPane.showMessageDialog(this, "Неверный логин или пароль", "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
}
