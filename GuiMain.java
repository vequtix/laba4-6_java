import MVC.Model.*;
import Persistence.*;
import Util.*;
import java.awt.*;
import java.awt.event.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

public class GuiMain {

    private static DatabaseManager<ClassicCocktail> cocktailDB;
    private static DatabaseManager<Ingredient> ingredientDB;
    private static ConfigManager configManager;
    private static Logger logger;

    private static final Color BG_COLOR = new Color(127, 199, 255);
    private static final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 15);
    private static final Font MONO_FONT = new Font("Sergoe UI", Font.BOLD, 14);

    public static void main(String[] args) {
        try {
            UIManager.put("Panel.background", BG_COLOR);
            UIManager.put("OptionPane.background", BG_COLOR);
            UIManager.put("OptionPane.messageBackground", BG_COLOR);
            UIManager.put("Dialog.background", BG_COLOR);
            UIManager.put("TextArea.background", BG_COLOR);
            UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
            UIManager.put("Label.font", new Font("Segoe UI", Font.BOLD, 14));
            UIManager.put("TextField.font", new Font("Segoe UI", Font.BOLD, 12));
            UIManager.put("TextArea.font", new Font("Segoe UI", Font.BOLD, 13));

            Color transparent = new Color(0, 0, 0, 0);
            UIManager.put("Button.focus", transparent);
            UIManager.put("CheckBox.focus", transparent);
            UIManager.put("RadioButton.focus", transparent);
            UIManager.put("ToggleButton.focus", transparent);
            UIManager.put("TabbedPane.focus", transparent);
            logger = new Logger("app.log");
            logger.log("=== Запуск приложения ===");

            configManager = new ConfigManager("config.properties");

            cocktailDB = new DatabaseManager<>("cocktails.db", new CocktailSerializer());
            ingredientDB = new DatabaseManager<>("ingredients.db", new IngredientSerializer());

            cocktailDB.load();
            ingredientDB.load();

            logger.log("Базы данных и конфигурация успешно загружены.");

        } catch (IOException e) {
            e.printStackTrace();
            if (logger != null) logger.logError("Критическая ошибка инициализации: " + e.getMessage());
            JOptionPane.showMessageDialog(null, "Ошибка инициализации БД: " + e.getMessage());
            return;
        }

        SwingUtilities.invokeLater(() -> new LoginFrame());
    }

    // ==========================================
    // -------------ОКНО АВТОРИЗАЦИИ-------------
    // ==========================================
    static class LoginFrame extends JFrame {
        JTextField loginField;
        JPasswordField passField;
        JButton loginButton;

        public LoginFrame() {
            super("Авторизация");
            setSize(350, 200); // Чуть увеличил высоту для комфорта
            setResizable(false);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            getContentPane().setBackground(BG_COLOR);
            setLayout(new BorderLayout(10, 10)); // Основной layout окна

            // Заголовок
            JLabel title = new JLabel("Авторизация", SwingConstants.CENTER);
            title.setFont(HEADER_FONT);
            title.setBorder(new EmptyBorder(10, 0, 0, 0)); // Отступ сверху
            add(title, BorderLayout.NORTH);

            // Центральная панель с полями
            JPanel fieldsPanel = new JPanel(new GridLayout(2, 1, 5, 10));
            fieldsPanel.setBackground(BG_COLOR);
            fieldsPanel.setBorder(new EmptyBorder(10, 20, 10, 20)); // Отступы по бокам

            // Панель логина
            JPanel loginPanel = new JPanel(new BorderLayout(10, 0)); // 10px между текстом и полем
            loginPanel.setBackground(BG_COLOR);
            JLabel loginLabel = new JLabel("Логин:");
            loginLabel.setPreferredSize(new Dimension(60, 25)); // Фиксированная ширина для выравнивания
            loginField = new JTextField();
            loginPanel.add(loginLabel, BorderLayout.WEST);
            loginPanel.add(loginField, BorderLayout.CENTER);

            // Панель пароля
            JPanel passPanel = new JPanel(new BorderLayout(10, 0));
            passPanel.setBackground(BG_COLOR);
            JLabel passLabel = new JLabel("Пароль:");
            passLabel.setPreferredSize(new Dimension(60, 25)); // Такая же ширина
            passField = new JPasswordField();
            passPanel.add(passLabel, BorderLayout.WEST);
            passPanel.add(passField, BorderLayout.CENTER);

            fieldsPanel.add(loginPanel);
            fieldsPanel.add(passPanel);
            add(fieldsPanel, BorderLayout.CENTER);

            // Кнопка внизу
            loginButton = new JButton("Войти");
            loginButton.setFocusPainted(false);
            loginButton.setFont(MAIN_FONT);

            // Панель для кнопки, чтобы добавить отступы
            JPanel btnPanel = new JPanel(new BorderLayout());
            btnPanel.setBackground(BG_COLOR);
            btnPanel.setBorder(new EmptyBorder(0, 20, 15, 20)); // Отступ снизу и по бокам
            btnPanel.add(loginButton, BorderLayout.CENTER); // Растягивает кнопку

            add(btnPanel, BorderLayout.SOUTH);

            loginButton.addActionListener(e -> performLogin());

            addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    logger.log("Приложение закрыто из окна авторизации.");
                }
            });

            setVisible(true);
        }

        private void performLogin() {
            String login = loginField.getText();
            String pass = new String(passField.getPassword());

            ConfigManager.User user = configManager.authenticate(login, pass);

            if (user != null) {
                logger.log("Успешный вход пользователя: " + user.getUsername() + " [Группа: " + user.getUserGroup() + "]");
                new MainMenuFrame(user);
                dispose();
            } else {
                logger.log("Неудачная попытка входа. Логин: " + login);
                JOptionPane.showMessageDialog(this, "Неверный логин или пароль", "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ==========================================
    // 2. ГЛАВНОЕ МЕНЮ
    // ==========================================
    static class MainMenuFrame extends JFrame {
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
                    logger.log("Приложение закрыто пользователем " + currentUser.getUsername());
                    System.exit(0);
                }
            });

            setLayout(new GridLayout(0, 1, 10, 10));
            getContentPane().setBackground(BG_COLOR);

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

                btnDebug.addActionListener(e -> {
                    System.out.println("Режим отладки включен.");
                    logger.log("ROOT: Включен режим отладки.");
                    JOptionPane.showMessageDialog(this, "Режим отладки включен.", "Режим отладки", JOptionPane.INFORMATION_MESSAGE);
                });

                btnAutoTests.addActionListener(e -> {
                    System.out.println("Запуск автотестов...");
                    logger.log("ROOT: Запущены автотесты.");

                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    PrintStream ps = new PrintStream(baos);
                    PrintStream oldOut = System.out;
                    System.setOut(ps);

                    try {
                        AutoTester tester = new AutoTester(logger);
                        tester.runTests();
                        logger.log("ROOT: Автотесты завершены.");
                    } catch (Exception ex) {
                        logger.logError("Ошибка при выполнении автотестов: " + ex.getMessage());
                    } finally {
                        System.out.flush();
                        System.setOut(oldOut);
                    }

                    String resultOutput = baos.toString();
                    System.out.println(resultOutput);

                    JLabel ta = new JLabel(resultOutput, SwingConstants.CENTER);
                    ta.setFont(MONO_FONT);
                    JOptionPane.showMessageDialog(this, ta, "Результаты автотестов", JOptionPane.INFORMATION_MESSAGE);
                });

                add(btnDebug);
                add(btnAutoTests);
            }

            add(btnExit);

            btnCocktails.addActionListener(e -> {
                logger.log("Переход в меню управления коктейлями.");
                setVisible(false);
                new CocktailManagerFrame(this);
            });

            btnIngredients.addActionListener(e -> {
                logger.log("Переход в меню управления ингредиентами.");
                setVisible(false);
                new IngredientManagerFrame(this);
            });

            btnExit.addActionListener(e -> {
                logger.log("Пользователь нажал Выход.");
                System.exit(0);
            });

            setVisible(true);
        }
    }

    // ==========================================
    // 3. УПРАВЛЕНИЕ КОКТЕЙЛЯМИ
    // ==========================================
    static class CocktailManagerFrame extends JFrame {
        JFrame parentFrame;
        JTextPane displayArea;

        public CocktailManagerFrame(JFrame parent) {
            super("Меню коктейлей");
            this.parentFrame = parent;
            setSize(900, 600);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            getContentPane().setBackground(BG_COLOR);

            addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) {
                    goBack();
                }
            });

            setLayout(new BorderLayout());

            JPanel topPanel = new JPanel(new GridLayout(1, 5, 5, 5));

            JButton btnBack = new JButton("Назад");
            btnBack.setFocusPainted(false);

            JButton btnAdd = new JButton("1. Добавить");
            JButton btnEdit = new JButton("2. Изменить");
            JButton btnDel = new JButton("3. Удалить");
            JButton btnList = new JButton("4. Просмотр");

            btnAdd.setFocusPainted(false);
            btnEdit.setFocusPainted(false);
            btnDel.setFocusPainted(false);
            btnList.setFocusPainted(false);

            topPanel.add(btnBack);
            topPanel.add(btnAdd);
            topPanel.add(btnEdit);
            topPanel.add(btnDel);
            topPanel.add(btnList);

            add(topPanel, BorderLayout.NORTH);

            displayArea = new JTextPane();
            displayArea = new JTextPane();
            displayArea.setEditable(false);
            displayArea.setFont(MONO_FONT);
            displayArea.setBackground(BG_COLOR); // Если нужно
            add(new JScrollPane(displayArea), BorderLayout.CENTER);
            displayArea.setEditable(false);
            displayArea.setFocusable(false);
            displayArea.setFont(MONO_FONT);
            // displayArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            add(new JScrollPane(displayArea), BorderLayout.CENTER);

            // --- ДОБАВЛЕНИЕ ---
            btnAdd.addActionListener(e -> {
                showAddCocktailDialog();
                getContentPane().setBackground(BG_COLOR);
            });

            // --- ИЗМЕНЕНИЕ ---
            btnEdit.addActionListener(e -> {
                String idStr = JOptionPane.showInputDialog(this, "Введите ID коктейля для изменения:", "Изменение данных", JOptionPane.QUESTION_MESSAGE);
                getContentPane().setBackground(BG_COLOR);

                if (idStr == null) return;

                try {
                    int id = Integer.parseInt(idStr);
                    ClassicCocktail existing = cocktailDB.get(id);

                    if (existing != null) {
                        JPanel inputPanel = new JPanel(new GridLayout(3, 2));
                        JTextField nameField = new JTextField(existing.getName());
                        JTextField authorField = new JTextField(existing.getAuthor());
                        JTextField descField = new JTextField(existing.getDescription());

                        inputPanel.add(new JLabel("Название:"), SwingConstants.CENTER); inputPanel.add(nameField);
                        inputPanel.add(new JLabel("Автор:"), SwingConstants.CENTER);    inputPanel.add(authorField);
                        inputPanel.add(new JLabel("Описание:"), SwingConstants.CENTER); inputPanel.add(descField);

                        int result = JOptionPane.showConfirmDialog(this, inputPanel, "Изменение данных", JOptionPane.OK_CANCEL_OPTION);

                        if (result == JOptionPane.OK_OPTION) {
                            existing.setName(nameField.getText());
                            existing.setAuthor(authorField.getText());
                            existing.setDescription(descField.getText());

                            cocktailDB.update(id, existing);
                            cocktailDB.save();

                            String msg = "Данные коктейля обновлены";
                            System.out.println(msg);
                            displayArea.setText(msg);
                            logger.log("Обновлен коктейль ID: " + id);
                        }
                    } else {
                        JOptionPane.showMessageDialog(this, "Коктейль с таким ID не найден. ", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                        logger.log("Попытка изменить несуществующий коктейль ID: " + id);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Ошибка. Введите корректный ID. ", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                    logger.logError("Ошибка ввода ID при редактировании коктейля: " + ex.getMessage());
                }
            });

            // --- УДАЛЕНИЕ ---
            btnDel.addActionListener(e -> {
                getContentPane().setBackground(BG_COLOR);
                String idStr = JOptionPane.showInputDialog(this, "Введите ID коктейля для удаления:", "Удаление коктейля", JOptionPane.QUESTION_MESSAGE);
                if (idStr != null) {
                    try {
                        int id = Integer.parseInt(idStr);
                        if (cocktailDB.delete(id)) {
                            cocktailDB.save();
                            String msg = "Коктейль успешно удалён";
                            System.out.println(msg);
                            displayArea.setText(msg);
                            logger.log("Удален коктейль ID: " + id);
                        } else {
                            JOptionPane.showMessageDialog(this, "Коктейль с таким ID не найден. ", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                            logger.log("Попытка удалить несуществующий коктейль ID: " + id);
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Ошибка. Введите корректный ID.", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                        logger.logError("Ошибка ввода ID при удалении коктейля: " + ex.getMessage());
                    }
                }
            });

            // --- ПРОСМОТР ---
            btnList.addActionListener(e -> {
                getContentPane().setBackground(BG_COLOR);
                logger.log("Запрос списка коктейлей.");
                StringBuilder sb = new StringBuilder();
                sb.append("================ СПИСОК КОКТЕЙЛЕЙ ================\n\n");

                for (ClassicCocktail c : cocktailDB.getAll()) {
                    double volume = 0;
                    double alcohol = c.calculateStrength();
                    for (CocktailStep step : c.getRecipe()) {
                        if (step.getIngredient() != null) {
                            volume += step.getIngredient().getVolumeML();
                        }
                    }

                    sb.append("ID: ").append(c.getId()).append("\n")
                            .append("Название: ").append(c.getName()).append("\n")
                            .append("Автор: ").append(c.getAuthor()).append("\n")
                            .append("Описание: ").append(c.getDescription()).append("\n")
                            .append("Характеристики: ").append(String.format("%.1f", volume)).append(" мл | ")
                            .append(String.format("%.1f", alcohol)).append("% алк.\n");

                    sb.append("Состав и приготовление:\n");
                    int stepNum = 1;
                    for (CocktailStep step : c.getRecipe()) {
                        sb.append("   ").append(stepNum).append(". ");

                        String actionName;
                        switch (step.getAction()) {
                            case POUR: actionName = "Налить"; break;
                            case STIR: actionName = "Размешать"; break;
                            case SHAKE: actionName = "Взболтать"; break;
                            case ADD: actionName = "Добавить"; break;
                            case WAIT: actionName = "Подождать"; break;
                            default: actionName = step.getAction().name();
                        }
                        sb.append(actionName);

                        if (step.getIngredient() != null) {
                            Ingredient ing = step.getIngredient();
                            sb.append(" ").append(ing.getName())
                                    .append(" (").append(ing.getVolumeML()).append(" мл)");
                        }
                        sb.append("\n");
                        stepNum++;
                    }

                    sb.append("--------------------------------------------------\n");
                }

                if (cocktailDB.getAll().isEmpty()) {
                    sb.append("Список пуст.");
                }

                System.out.println(sb.toString());
                displayArea.setText(sb.toString());
                displayArea.setCaretPosition(0);
            });

            btnBack.addActionListener(e -> goBack());
            setVisible(true);
        }

        private void showAddCocktailDialog() {
            JDialog dialog = new JDialog(this, "Создание нового коктейля", true);
            dialog.setSize(800, 600);
            dialog.setLocationRelativeTo(this);
            dialog.setLayout(new BorderLayout());

            JPanel infoPanel = new JPanel(new GridLayout(5, 2, 5, 5));
            infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            JTextField nameField = new JTextField();
            JTextField authorField = new JTextField();
            JTextField descField = new JTextField();

            infoPanel.add(new JLabel(" Название:")); infoPanel.add(nameField);
            infoPanel.add(new JLabel(" Автор:"));    infoPanel.add(authorField);
            infoPanel.add(new JLabel(" Описание:")); infoPanel.add(descField);

            dialog.add(infoPanel, BorderLayout.NORTH);

            DefaultListModel<String> listModel = new DefaultListModel<>();
            JList<String> stepsList = new JList<>(listModel);
            List<CocktailStep> tempRecipe = new ArrayList<>();

            JLabel statsLabel = new JLabel("Объем: 0 мл | Крепость: 0.0 %");
            statsLabel.setHorizontalAlignment(SwingConstants.CENTER);
            statsLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
            statsLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

            JPanel centerPanel = new JPanel(new BorderLayout());
            TitledBorder titledBorder = BorderFactory.createTitledBorder("РЕЦЕПТ ПРИГОТОВЛЕНИЯ");
            titledBorder.setTitleJustification(TitledBorder.CENTER);
            titledBorder.setTitleFont(new Font("SansSerif", Font.BOLD, 14));
            centerPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(15, 10, 0, 10),
                    titledBorder
            ));

            centerPanel.add(new JScrollPane(stepsList), BorderLayout.CENTER);
            centerPanel.add(statsLabel, BorderLayout.SOUTH);

            dialog.add(centerPanel, BorderLayout.CENTER);

            JPanel actionPanel = new JPanel(new GridLayout(2, 1));
            JPanel selectionPanel = new JPanel(new FlowLayout());

            JComboBox<IngredientWrapper> ingredientBox = new JComboBox<>();
            for (Ingredient i : ingredientDB.getAll()) {
                ingredientBox.addItem(new IngredientWrapper(i));
            }

            JComboBox<ActionWrapper> actionBox = new JComboBox<>();
            for (MVC.Model.Action action : MVC.Model.Action.values()) {
                actionBox.addItem(new ActionWrapper(action));
            }

            JButton addStepBtn = new JButton("Добавить шаг");

            selectionPanel.add(new JLabel("Действие:"));
            selectionPanel.add(actionBox);
            selectionPanel.add(new JLabel("Ингредиент:"));
            selectionPanel.add(ingredientBox);
            selectionPanel.add(addStepBtn);

            JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton saveBtn = new JButton("Сохранить коктейль");
            JButton cancelBtn = new JButton("Отмена");

            controlPanel.add(saveBtn);
            controlPanel.add(cancelBtn);

            actionPanel.add(selectionPanel);
            actionPanel.add(controlPanel);
            dialog.add(actionPanel, BorderLayout.SOUTH);

            Runnable updateStats = () -> {
                double totalVol = 0;
                double totalAlcVol = 0;
                for (CocktailStep step : tempRecipe) {
                    if (step.getIngredient() != null) {
                        Ingredient i = step.getIngredient();
                        totalVol += i.getVolumeML();
                        totalAlcVol += i.getVolumeML() * (i.getAlcoholPercent() / 100.0);
                    }
                }
                double strength = (totalVol == 0) ? 0 : (totalAlcVol / totalVol) * 100;
                statsLabel.setText(String.format("Итого: Объем: %.1f мл | Крепость: %.1f %%", totalVol, strength));
            };

            addStepBtn.addActionListener(e -> {
                ActionWrapper actionWrap = (ActionWrapper) actionBox.getSelectedItem();
                MVC.Model.Action action = actionWrap.action;

                IngredientWrapper wrapper = (IngredientWrapper) ingredientBox.getSelectedItem();

                if (wrapper == null && action != MVC.Model.Action.WAIT && action != MVC.Model.Action.STIR && action != MVC.Model.Action.SHAKE) {
                    JOptionPane.showMessageDialog(dialog, "Для этого действия нужно выбрать ингредиент!");
                    return;
                }

                Ingredient ing = (wrapper != null) ? wrapper.ingredient : null;
                CocktailStep step;
                String desc;

                if (action == MVC.Model.Action.WAIT || action == MVC.Model.Action.STIR || action == MVC.Model.Action.SHAKE) {
                    step = new CocktailStep(action, null);
                    desc = actionWrap.getRussianName();
                } else {
                    if (ing == null) {
                        JOptionPane.showMessageDialog(dialog, "Выберите ингредиент!");
                        return;
                    }
                    step = new CocktailStep(action, ing);
                    desc = actionWrap.getRussianName() + " " + ing.getName() + " (" + ing.getVolumeML() + " мл)";
                }

                tempRecipe.add(step);
                listModel.addElement((tempRecipe.size()) + ". " + desc);
                updateStats.run();
            });

            saveBtn.addActionListener(e -> {
                if (nameField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Введите название коктейля!", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                if (tempRecipe.isEmpty()) {
                    int confirm = JOptionPane.showConfirmDialog(dialog, "Рецепт пуст. Все равно создать?", "Внимание", JOptionPane.YES_NO_OPTION);
                    if (confirm != JOptionPane.YES_OPTION) return;
                }

                try {
                    ClassicCocktail newCocktail = new ClassicCocktail(nameField.getText(), new ArrayList<>(tempRecipe));
                    newCocktail.setAuthor(authorField.getText());
                    newCocktail.setDescription(descField.getText());

                    int id = cocktailDB.add(newCocktail);
                    cocktailDB.save();

                    String msg = "Коктейль создан с ID " + id;
                    System.out.println(msg);
                    displayArea.setText(msg);
                    logger.log("Создан новый коктейль: " + newCocktail.getName() + " (ID: " + id + ") Шагов: " + tempRecipe.size());
                    dialog.dispose();
                } catch (IOException ex) {
                    ex.printStackTrace();
                    logger.logError("Ошибка сохранения коктейля: " + ex.getMessage());
                }
            });

            cancelBtn.addActionListener(e -> dialog.dispose());
            dialog.setVisible(true);
        }

        private void goBack() {
            logger.log("Возврат в главное меню из меню коктейлей.");
            dispose();
            parentFrame.setVisible(true);
        }

        class IngredientWrapper {
            Ingredient ingredient;
            public IngredientWrapper(Ingredient ingredient) { this.ingredient = ingredient; }
            @Override public String toString() { return ingredient.getName() + " (" + ingredient.getVolumeML() + " мл, " + ingredient.getAlcoholPercent() + "%)"; }
        }

        class ActionWrapper {
            MVC.Model.Action action;
            public ActionWrapper(MVC.Model.Action action) { this.action = action; }
            public String getRussianName() {
                switch (action) {
                    case POUR: return "Налить";
                    case STIR: return "Размешать";
                    case SHAKE: return "Взболтать";
                    case ADD: return "Добавить";
                    case WAIT: return "Подождать";
                    default: return action.name();
                }
            }
            @Override public String toString() { return getRussianName() + " (" + action.name() + ")"; }
        }
    }

    // ==========================================
    // 4. УПРАВЛЕНИЕ ИНГРЕДИЕНТАМИ
    // ==========================================
    static class IngredientManagerFrame extends JFrame {
        JFrame parentFrame;
        JTextArea displayArea;

        public IngredientManagerFrame(JFrame parent) {
            super("Меню ингредиентов");
            this.parentFrame = parent;
            setSize(700, 500);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

            addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) {
                    goBack();
                }
            });

            setLayout(new BorderLayout());

            JPanel topPanel = new JPanel(new GridLayout(1, 5, 5, 5));
            JButton btnBack = new JButton("Назад");
            JButton btnAdd = new JButton("1. Добавить");
            JButton btnEdit = new JButton("2. Изменить");
            JButton btnDel = new JButton("3. Удалить");
            JButton btnList = new JButton("4. Просмотр");

            btnBack.setFocusPainted(false); btnAdd.setFocusPainted(false);
            btnEdit.setFocusPainted(false); btnDel.setFocusPainted(false); btnList.setFocusPainted(false);

            topPanel.add(btnBack); topPanel.add(btnAdd); topPanel.add(btnEdit);
            topPanel.add(btnDel); topPanel.add(btnList);
            add(topPanel, BorderLayout.NORTH);

            displayArea = new JTextArea();
            displayArea.setEditable(false);
            displayArea.setFont(MONO_FONT);
            add(new JScrollPane(displayArea), BorderLayout.CENTER);

            // --- ДОБАВЛЕНИЕ ИНГРЕДИЕНТА ---
            btnAdd.addActionListener(e -> {
                JPanel inputPanel = new JPanel(new GridLayout(5, 1, 5, 5));
                JRadioButton rAlco = new JRadioButton("Алкогольный");
                JRadioButton rNonAlco = new JRadioButton("Безалкогольный");
                rAlco.setBackground(BG_COLOR);
                rNonAlco.setBackground(BG_COLOR);
                rNonAlco.setSelected(true);
                ButtonGroup group = new ButtonGroup();
                group.add(rAlco); group.add(rNonAlco);

                JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                radioPanel.add(rAlco); radioPanel.add(rNonAlco);

                JTextField nameField = new JTextField();
                JTextField volumeField = new JTextField();

                inputPanel.add(new JLabel("Тип ингредиента:"));
                inputPanel.add(radioPanel);
                inputPanel.add(new JLabel("Название:"));
                inputPanel.add(nameField);
                inputPanel.add(new JLabel("Объем (мл):"));
                inputPanel.add(volumeField);

                // Увеличиваем отступы
                inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, -50, 10));

                int result = JOptionPane.showConfirmDialog(this, inputPanel, "Добавление ингредиента", JOptionPane.OK_CANCEL_OPTION);

                if (result == JOptionPane.OK_OPTION) {
                    try {
                        String name = nameField.getText().trim();
                        if (name.isEmpty()) {
                            JOptionPane.showMessageDialog(this, "Ошибка. Введите название.", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                            return;
                        }
                        double volume = Double.parseDouble(volumeField.getText());
                        if (volume < 0) {
                            JOptionPane.showMessageDialog(this, "Объем не может быть отрицательным!", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                            return;
                        }

                        Ingredient ing;
                        if (rAlco.isSelected()) {
                            String alcStr = JOptionPane.showInputDialog(this, "Введите крепость (%):", "Параметры алкоголя", JOptionPane.QUESTION_MESSAGE);
                            if (alcStr == null) return;
                            double alc = Double.parseDouble(alcStr);

                            if (alc < 0 || alc > 100) {
                                JOptionPane.showMessageDialog(this, "Крепость должна быть от 0 до 100%!");
                                return;
                            }

                            ing = new AlcoIngredient(name, volume, alc);
                            ing.setType("алкогольный");
                        } else {
                            ing = new NonAlcoIngredient(name, volume);
                            ing.setType("безалкогольный");
                        }

                        int id = ingredientDB.add(ing);
                        ingredientDB.save();

                        String msg = "Ингредиент добавлен с ID " + id;
                        System.out.println(msg);
                        displayArea.setText(msg);
                        logger.log("Добавлен ингредиент: " + ing.getName() + " (ID: " + id + ")");

                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Ошибка. Введите объем ингредиента.", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }
                }
            });

            // --- РЕДАКТИРОВАНИЕ ИНГРЕДИЕНТА (ОБНОВЛЕНО) ---
            btnEdit.addActionListener(e -> {
                String idStr = JOptionPane.showInputDialog(this, "Введите ID ингредиента для изменения:", "Изменение данных", JOptionPane.QUESTION_MESSAGE);
                if (idStr == null) return;
                try {
                    int id = Integer.parseInt(idStr);
                    Ingredient existing = ingredientDB.get(id);
                    if (existing != null) {

                        // Панель редактирования
                        JPanel editPanel = new JPanel(new GridLayout(0, 1, 5, 5));

                        JTextField nameField = new JTextField(existing.getName());
                        JTextField volumeField = new JTextField(String.valueOf(existing.getVolumeML()));
                        JTextField alcField = new JTextField();

                        // Радиокнопки типа
                        JRadioButton rAlco = new JRadioButton("Алкогольный");
                        JRadioButton rNonAlco = new JRadioButton("Безалкогольный");
                        ButtonGroup group = new ButtonGroup();
                        group.add(rAlco); group.add(rNonAlco);

                        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                        radioPanel.add(rAlco); radioPanel.add(rNonAlco);

                        // Предзаполнение полей
                        boolean isAlcoOld = existing instanceof AlcoIngredient;
                        if (isAlcoOld) {
                            rAlco.setSelected(true);
                            alcField.setText(String.valueOf(existing.getAlcoholPercent()));
                        } else {
                            rNonAlco.setSelected(true);
                            alcField.setText("0.0");
                            alcField.setEnabled(false); // Блокируем поле крепости
                        }

                        // Логика блокировки поля крепости
                        rAlco.addActionListener(ev -> alcField.setEnabled(true));
                        rNonAlco.addActionListener(ev -> {
                            alcField.setText("0.0");
                            alcField.setEnabled(false);
                        });

                        editPanel.add(new JLabel("Название:"));
                        editPanel.add(nameField);
                        editPanel.add(new JLabel("Объем (мл):"));
                        editPanel.add(volumeField);
                        editPanel.add(new JLabel("Тип:"));
                        editPanel.add(radioPanel);
                        editPanel.add(new JLabel("Крепость (%):"));
                        editPanel.add(alcField);

                        editPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

                        int option = JOptionPane.showConfirmDialog(this, editPanel, "Редактирование ингредиента (ID " + id + ")", JOptionPane.OK_CANCEL_OPTION);

                        if (option == JOptionPane.OK_OPTION) {
                            String newName = nameField.getText().trim();
                            double newVol = Double.parseDouble(volumeField.getText());
                            double newAlc = Double.parseDouble(alcField.getText());

                            // ВАЛИДАЦИЯ
                            if (newVol < 0) {
                                JOptionPane.showMessageDialog(this, "Объем не может быть отрицательным!");
                                return;
                            }
                            if (rAlco.isSelected() && (newAlc < 0 || newAlc > 100)) {
                                JOptionPane.showMessageDialog(this, "Крепость должна быть от 0 до 100%!");
                                return;
                            }

                            // Пересоздание объекта (так как тип мог измениться)
                            Ingredient updated;
                            if (rAlco.isSelected()) {
                                updated = new AlcoIngredient(newName, newVol, newAlc);
                                updated.setType("алкогольный");
                            } else {
                                updated = new NonAlcoIngredient(newName, newVol);
                                updated.setType("безалкогольный");
                            }

                            updated.setId(id);

                            // Обновляем в базе
                            ingredientDB.update(id, updated);
                            ingredientDB.save();

                            String msg = "Данные ингредиента обновлены";
                            System.out.println(msg);
                            displayArea.setText(msg);
                            logger.log("Обновлен ингредиент ID: " + id);
                        }
                    } else {
                        JOptionPane.showMessageDialog(this, "Ингредиент с таким ID не найден. ", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Ошибка. Попробуйте еще раз ввести число.", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Ошибка. Попробуйте еще раз ввести число.", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                    logger.logError("Ошибка при редактировании ингредиента: " + ex.getMessage());
                }
            });

            // --- УДАЛЕНИЕ ---
            btnDel.addActionListener(e -> {
                String idStr = JOptionPane.showInputDialog(this, "Введите ID:", "Удаление ингредиента", JOptionPane.QUESTION_MESSAGE);
                if (idStr != null) {
                    try {
                        int id = Integer.parseInt(idStr);
                        if (ingredientDB.delete(id)) {
                            ingredientDB.save();
                            String msg = "Ингредиент успешно удалён";
                            System.out.println(msg);
                            displayArea.setText(msg);
                            logger.log("Удален ингредиент ID: " + id);
                        } else {
                            JOptionPane.showMessageDialog(this, "Ингредиент с таким ID не найден. ", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                            logger.log("Попытка удалить несуществующий ингредиент ID: " + id);
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Ингредиент с таким ID не найден. ", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                        logger.logError("Ошибка при удалении ингредиента: " + ex.getMessage());
                    }
                }
            });

            // --- ПРОСМОТР ---
            btnList.addActionListener(e -> {
                logger.log("Запрос списка ингредиентов.");
                StringBuilder sb = new StringBuilder();
                sb.append("============= СПИСОК ИНГРЕДИЕНТОВ =============\n\n");

                for (Ingredient i : ingredientDB.getAll()) {
                    sb.append("ID: ").append(i.getId()).append("\n")
                            .append("Название: ").append(i.getName()).append("\n")
                            .append("Тип: ").append(i.getType()).append("\n")
                            .append("Объем: ").append(i.getVolumeML()).append(" мл\n");

                    if (i.getAlcoholPercent() > 0) {
                        sb.append("Крепость: ").append(i.getAlcoholPercent()).append("%\n");
                    }

                    sb.append("-----------------------------------------------\n");
                }

                if (ingredientDB.getAll().isEmpty()) {
                    sb.append("Список пуст.");
                }

                System.out.println(sb.toString());
                displayArea.setText(sb.toString());
                displayArea.setCaretPosition(0);
            });

            btnBack.addActionListener(e -> goBack());
            setVisible(true);
        }

        private void goBack() {
            logger.log("Возврат в главное меню из меню ингредиентов.");
            dispose();
            parentFrame.setVisible(true);
        }
    }
}
