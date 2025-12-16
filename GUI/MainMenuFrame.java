package GUI;

import Util.AutoTester;
import Persistence.ConfigManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class MainMenuFrame extends JFrame {
    ConfigManager.User currentUser;

    public MainMenuFrame(ConfigManager.User user) {
        super("Главное меню - " + user.getUsername());
        this.currentUser = user;
        boolean isRoot = user.getUserGroup().equalsIgnoreCase("root");

        int height = isRoot ? 400 : 220;
        setSize(400, height);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                App.logger.log("Приложение закрыто пользователем " + currentUser.getUsername());
                System.exit(0);
            }
        });

        setLayout(new GridLayout(0, 1, 10, 10));
        getContentPane().setBackground(Theme.BG_COLOR);

        if (isRoot) {
            JLabel rootLabel = new JLabel("● РЕЖИМ АДМИНИСТРАТОРА ●", SwingConstants.CENTER);
            rootLabel.setForeground(Color.RED);
            rootLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            add(rootLabel);
        }

        JButton btnCocktails = new JButton("Управление коктейлями");
        JButton btnIngredients = new JButton("Управление ингредиентами");
        JButton btnExit = new JButton("Выход");

        btnCocktails.setFocusPainted(false);
        btnIngredients.setFocusPainted(false);
        btnExit.setFocusPainted(false);

        add(btnCocktails);
        add(btnIngredients);

        if (isRoot) {
            JButton btnDebug = new JButton("Включить режим отладки");
            JButton btnAutoTests = new JButton("Запустить автотесты");

            btnDebug.setFocusPainted(false);
            btnAutoTests.setFocusPainted(false);

            // ------------------------------------------- Отладка
            btnDebug.addActionListener(e -> {
                System.out.println("Режим отладки включен.");
                App.logger.log("ROOT: Включен режим отладки.");
                JOptionPane.showMessageDialog(this, "Режим отладки включен.", "Режим отладки", JOptionPane.INFORMATION_MESSAGE);
            });
            // ------------------------------------------- Автотесты
            btnAutoTests.addActionListener(e -> {
                System.out.println("Запуск автотестов...");
                App.logger.log("ROOT: Запущены автотесты.");

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                PrintStream ps = new PrintStream(baos);
                PrintStream oldOut = System.out;
                System.setOut(ps);

                try {
                    AutoTester tester = new AutoTester(App.logger);
                    tester.runTests();
                    App.logger.log("ROOT: Автотесты завершены.");
                } catch (Exception ex) {
                    App.logger.logError("Ошибка при выполнении автотестов: " + ex.getMessage());
                } finally {
                    System.out.flush();
                    System.setOut(oldOut);
                }
                String resultOutput = baos.toString();
                System.out.println(resultOutput);

                JLabel ta = new JLabel(resultOutput, SwingConstants.CENTER);
                ta.setFont(Theme.MONO_FONT);
                JOptionPane.showMessageDialog(this, ta, "Результаты автотестов", JOptionPane.INFORMATION_MESSAGE);
            });

            add(btnDebug);
            add(btnAutoTests);
        }

        add(btnExit);

        btnCocktails.addActionListener(e -> {
            App.logger.log("Переход в меню управления коктейлями.");
            setVisible(false);
            new CocktailManagerFrame(this);
        });

        btnIngredients.addActionListener(e -> {
            App.logger.log("Переход в меню управления ингредиентами.");
            setVisible(false);
            new IngredientManagerFrame(this);
        });

        btnExit.addActionListener(e -> {
            App.logger.log("Пользователь нажал Выход.");
            System.exit(0);
        });

        setVisible(true);
    }
}
