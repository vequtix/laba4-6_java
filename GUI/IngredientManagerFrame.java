package GUI;

import MVC.Model.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

public class IngredientManagerFrame extends JFrame {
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
        displayArea.setFont(Theme.MONO_FONT);
        add(new JScrollPane(displayArea), BorderLayout.CENTER);

        // ------------------------------------------------------------------------------ 1. Добавить
        btnAdd.addActionListener(e -> {
            JPanel inputPanel = new JPanel(new GridLayout(5, 1, 5, 5));
            JRadioButton rAlco = new JRadioButton("Алкогольный");
            JRadioButton rNonAlco = new JRadioButton("Безалкогольный");
            rAlco.setBackground(Theme.BG_COLOR);
            rNonAlco.setBackground(Theme.BG_COLOR);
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

                    int id = App.ingredientDB.add(ing);
                    App.ingredientDB.save();

                    String msg = "Ингредиент добавлен с ID " + id;
                    System.out.println(msg);
                    displayArea.setText(msg);
                    App.logger.log("Добавлен ингредиент: " + ing.getName() + " (ID: " + id + ")");

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Ошибка. Введите объем ингредиента.", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        });

        // ----------------------------------------------------------------------- 2. Изменить
        btnEdit.addActionListener(e -> {
            String idStr = JOptionPane.showInputDialog(this, "Введите ID ингредиента для изменения:", "Изменение данных", JOptionPane.QUESTION_MESSAGE);
            if (idStr == null) return;
            try {
                int id = Integer.parseInt(idStr);
                Ingredient existing = App.ingredientDB.get(id);
                if (existing != null) {

                    JPanel editPanel = new JPanel(new GridLayout(0, 1, 5, 5));

                    JTextField nameField = new JTextField(existing.getName());
                    JTextField volumeField = new JTextField(String.valueOf(existing.getVolumeML()));
                    JTextField alcField = new JTextField();

                    JRadioButton rAlco = new JRadioButton("Алкогольный");
                    JRadioButton rNonAlco = new JRadioButton("Безалкогольный");
                    ButtonGroup group = new ButtonGroup();
                    group.add(rAlco); group.add(rNonAlco);

                    JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                    radioPanel.add(rAlco); radioPanel.add(rNonAlco);

                    boolean isAlcoOld = existing instanceof AlcoIngredient;
                    if (isAlcoOld) {
                        rAlco.setSelected(true);
                        alcField.setText(String.valueOf(existing.getAlcoholPercent()));
                    } else {
                        rNonAlco.setSelected(true);
                        alcField.setText("0.0");
                        alcField.setEnabled(false);
                    }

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

                        if (newVol < 0) {
                            JOptionPane.showMessageDialog(this, "Объем не может быть отрицательным!");
                            return;
                        }
                        if (rAlco.isSelected() && (newAlc < 0 || newAlc > 100)) {
                            JOptionPane.showMessageDialog(this, "Крепость должна быть от 0 до 100%!");
                            return;
                        }

                        Ingredient updated;
                        if (rAlco.isSelected()) {
                            updated = new AlcoIngredient(newName, newVol, newAlc);
                            updated.setType("алкогольный");
                        } else {
                            updated = new NonAlcoIngredient(newName, newVol);
                            updated.setType("безалкогольный");
                        }

                        updated.setId(id);

                        App.ingredientDB.update(id, updated);
                        App.ingredientDB.save();

                        String msg = "Данные ингредиента обновлены";
                        System.out.println(msg);
                        displayArea.setText(msg);
                        App.logger.log("Обновлен ингредиент ID: " + id);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Ингредиент с таким ID не найден. ", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ошибка. Введите корректный ID.", "Ошибка", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        // --------------------------------------------------------------------------- 3. Удалить
        btnDel.addActionListener(e -> {
            String idStr = JOptionPane.showInputDialog(this, "Введите ID для удаления:", "Удаление", JOptionPane.QUESTION_MESSAGE);
            if (idStr != null) {
                try {
                    int id = Integer.parseInt(idStr);
                    if (App.ingredientDB.delete(id)) {
                        App.ingredientDB.save();
                        String msg = "Ингредиент успешно удалён";
                        System.out.println(msg);
                        displayArea.setText(msg);
                        App.logger.log("Удален ингредиент ID: " + id);
                    } else {
                        JOptionPane.showMessageDialog(this, "Ингредиент не найден.");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Ошибка ввода ID.");
                }
            }
        });

        // ---------------------------------------------------------------------- 4. Просмотр
        btnList.addActionListener(e -> {
            App.logger.log("Запрос списка ингредиентов.");
            StringBuilder sb = new StringBuilder();
            sb.append("============= СПИСОК ИНГРЕДИЕНТОВ =============\n");

            for (Ingredient i : App.ingredientDB.getAll()) {
                sb.append("ID: ").append(i.getId()).append("\n")
                        .append("Название: ").append(i.getName()).append("\n")
                        .append("Тип: ").append(i.getType()).append("\n")
                        .append("Объем: ").append(i.getVolumeML()).append(" мл");

                if (i.getAlcoholPercent() > 0) {
                    sb.append("\nКрепость: ").append(i.getAlcoholPercent()).append(" %");
                }

                sb.append("\n-----------------------------------------------\n");
            }

            if (App.ingredientDB.getAll().isEmpty()) {
                sb.append("Список пуст.");
            }

            displayArea.setText(sb.toString());
            displayArea.setCaretPosition(0);
        });

        btnBack.addActionListener(e -> goBack());

        setVisible(true);
    }

    private void goBack() {
        App.logger.log("Возврат в главное меню из меню ингредиентов.");
        dispose();
        parentFrame.setVisible(true);
    }
}
