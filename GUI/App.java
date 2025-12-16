package GUI;

import MVC.Model.*;
import Persistence.*;
import Util.*;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class App {

    public static DatabaseManager<ClassicCocktail> cocktailDB;
    public static DatabaseManager<Ingredient> ingredientDB;
    public static ConfigManager configManager;
    public static Logger logger;

    public static void main(String[] args) {
        try {
            // -------------------------------------------------------- UI
            UIManager.put("Panel.background", Theme.BG_COLOR);
            UIManager.put("OptionPane.background", Theme.BG_COLOR);
            UIManager.put("OptionPane.messageBackground", Theme.BG_COLOR);
            UIManager.put("Dialog.background", Theme.BG_COLOR);
            UIManager.put("TextArea.background", Theme.BG_COLOR);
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
}
