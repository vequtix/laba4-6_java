package GUI;

import MVC.Model.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CocktailManagerFrame extends JFrame {
    JFrame parentFrame;
    JTextPane displayArea;

    public CocktailManagerFrame(JFrame parent) {
        super("Меню коктейлей");
        this.parentFrame = parent;
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        getContentPane().setBackground(Theme.BG_COLOR);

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

        btnBack.setFocusPainted(false);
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
        displayArea.setEditable(false);
        displayArea.setFocusable(false);
        displayArea.setFont(Theme.MONO_FONT);
        displayArea.setBackground(Theme.BG_COLOR);
        add(new JScrollPane(displayArea), BorderLayout.CENTER);

        // -------------------------------------------------------------------------- 1. Добавить
        btnAdd.addActionListener(e -> {
            showAddCocktailDialog();
            getContentPane().setBackground(Theme.BG_COLOR);
        });

        // -------------------------------------------------------------------------- 2. Изменить
        btnEdit.addActionListener(e -> {
            String idStr = JOptionPane.showInputDialog(this, "Введите ID коктейля для изменения:", "Изменение данных", JOptionPane.QUESTION_MESSAGE);
            getContentPane().setBackground(Theme.BG_COLOR);

            if (idStr == null) return;

            try {
                int id = Integer.parseInt(idStr);
                ClassicCocktail existing = App.cocktailDB.get(id);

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

                        App.cocktailDB.update(id, existing);
                        App.cocktailDB.save();

                        String msg = "Данные коктейля обновлены";
                        System.out.println(msg);
                        displayArea.setText(msg);
                        App.logger.log("Обновлен коктейль ID: " + id);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Коктейль с таким ID не найден. ", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                    App.logger.log("Попытка изменить несуществующий коктейль ID: " + id);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ошибка. Введите корректный ID. ", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                App.logger.logError("Ошибка ввода ID при редактировании коктейля: " + ex.getMessage());
            }
        });

        // ------------------------------------------------------------------------------------- 3. Удалить
        btnDel.addActionListener(e -> {
            getContentPane().setBackground(Theme.BG_COLOR);
            String idStr = JOptionPane.showInputDialog(this, "Введите ID коктейля для удаления:", "Удаление коктейля", JOptionPane.QUESTION_MESSAGE);
            if (idStr != null) {
                try {
                    int id = Integer.parseInt(idStr);
                    if (App.cocktailDB.delete(id)) {
                        App.cocktailDB.save();
                        String msg = "Коктейль успешно удалён";
                        System.out.println(msg);
                        displayArea.setText(msg);
                        App.logger.log("Удален коктейль ID: " + id);
                    } else {
                        JOptionPane.showMessageDialog(this, "Коктейль с таким ID не найден. ", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                        App.logger.log("Попытка удалить несуществующий коктейль ID: " + id);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Ошибка. Введите корректный ID.", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                    App.logger.logError("Ошибка ввода ID при удалении коктейля: " + ex.getMessage());
                }
            }
        });

        // -------------------------------------------------------------------- 4. Просмотр
        btnList.addActionListener(e -> {
            getContentPane().setBackground(Theme.BG_COLOR);
            App.logger.log("Запрос списка коктейлей.");
            StringBuilder sb = new StringBuilder();
            sb.append("================ СПИСОК КОКТЕЙЛЕЙ ================\n");

            for (ClassicCocktail c : App.cocktailDB.getAll()) {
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

            if (App.cocktailDB.getAll().isEmpty()) {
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
        for (Ingredient i : App.ingredientDB.getAll()) {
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

                int id = App.cocktailDB.add(newCocktail);
                App.cocktailDB.save();

                String msg = "Коктейль создан с ID " + id;
                System.out.println(msg);
                displayArea.setText(msg);
                App.logger.log("Создан новый коктейль: " + newCocktail.getName() + " (ID: " + id + ") Шагов: " + tempRecipe.size());
                dialog.dispose();
            } catch (IOException ex) {
                ex.printStackTrace();
                App.logger.logError("Ошибка сохранения коктейля: " + ex.getMessage());
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());
        dialog.setVisible(true);
    }

    private void goBack() {
        App.logger.log("Возврат в главное меню из меню коктейлей.");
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
