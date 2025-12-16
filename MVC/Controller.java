package MVC;
import MVC.Model.*;
import Persistence.*;
import Util.*;

import java.io.IOException;
import java.util.Scanner;

public class Controller {
    private DatabaseManager<ClassicCocktail> cocktailsDB;
    private DatabaseManager<Ingredient> ingredientsDB;
    private Logger logger;
    private ConfigManager config;
    private View view;
    private Scanner scanner;
    private boolean isRoot;
    private boolean debugMode;
    private boolean autoTests;
    private ConfigManager.User currentUser;

    public Controller(Logger logger, ConfigManager config, View view) {
        this.logger = logger;
        this.config = config;
        this.view = view;
        this.cocktailsDB = new DatabaseManager<>("cocktails.db", new CocktailSerializer());
        this.ingredientsDB = new DatabaseManager<>("ingredients.db", new IngredientSerializer());
        this.scanner = new Scanner(System.in);
        this.debugMode = config.isDebugMode();
        this.autoTests = config.isAutoTests();

        if (config.isAutoTests()) {
            AutoTester tester = new AutoTester(logger);
            tester.runTests();
        }

        try {
            cocktailsDB.load();
            ingredientsDB.load();
            logger.log("Базы данных загружены");
        } catch (IOException e) {
            logger.logError("Ошибка загрузки баз данных: " + e.getMessage());
        }
    }
    // Аутентификация
    public boolean authenticate() {
        for (int i = 0; i < 3; i++) {
            System.out.print("Введите логин: ");
            String login = scanner.nextLine();
            System.out.print("Введите пароль: ");
            String password = scanner.nextLine();

            ConfigManager.User user = config.authenticate(login, password);

            if (user != null) {
                currentUser = user;
                isRoot = user.getUserGroup().equalsIgnoreCase("root");
                System.out.println("Добро пожаловать, " + user.getUsername());
                logger.log("Пользователь " + user.getUsername() +
                        " вошел в систему с правами " + user.getUserGroup());
                return true;
            }

            System.out.println("Неверный логин или пароль. Попробуйте еще.");
        }
        System.out.println("Превышено количество попыток. Выход.");
        return false;
    }

    public void mainMenu() {
        if (!authenticate()) {
            return;
        }

        if (autoTests) {
            logger.log("Автотесты запущены автоматически.");
        }

        while (true) {
            view.showMainMenu(currentUser.getUsername(), currentUser.getUserGroup());

            // ROOT
            if (isRoot) {
                System.out.println("//////////////////////////");
                System.out.println("///////////root///////////");
                System.out.println("//////////////////////////");
                view.printSeparator();
                System.out.println("3. Отладка");
                view.printSeparator();
                System.out.println("4. Автотесты");
                view.printSeparator();
            }

            int choice = view.getUserInputInt("Выберите пункт меню: ");

            switch (choice) {
                case 1:
                    manageCocktailsMenu();
                    break;
                case 2:
                    manageIngredientsMenu();
                    break;
                case 3:
                    if (isRoot) {
                        System.out.println("Режим отладки включен.");
                        logger.log("Включен режим отладки.");
                    } else {
                        System.out.println("Доступ запрещен.");
                    }
                    break;
                case 4:
                    if (isRoot) {
                        System.out.println("Запуск автотестов...");
                        logger.log("Автотесты запущены пользователем.");
                        AutoTester tester = new AutoTester(logger);
                        tester.runTests();
                    } else {
                        System.out.println("Доступ запрещен.");
                    }
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Неверный пункт меню.");
            }
        }
    }

    private void manageCocktailsMenu() {
        boolean back = false;
        while (!back) {
            view.showCocktailsMenu();
            int choice = view.getUserInputInt("Выберите действие с коктейлями: ");
            try {
                switch (choice) {
                    case 1:
                        addCocktail();
                        break;
                    case 2:
                        updateCocktail();
                        break;
                    case 3:
                        deleteCocktail();
                        break;
                    case 4:
                        listCocktails();
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        view.showMessage("Некорректный выбор.");
                }
            } catch (IOException e) {
                logger.logError("Ошибка работы с базой коктейлей: " + e.getMessage());
                view.showMessage("Произошла ошибка при работе с базой коктейлей.");
            }
        }
    }

    private void addCocktail() throws IOException {
        ClassicCocktail cocktail = view.inputCocktailData(ingredientsDB.getAll());

        int id = cocktailsDB.add(cocktail);
        cocktailsDB.save();
        logger.log("Добавлен коктейль с ID " + id);
        view.showMessage("Коктейль добавлен с ID " + id);
    }

    private void updateCocktail() throws IOException {
        int id = view.getUserInputInt("Введите ID коктейля для изменения: ");
        ClassicCocktail existing = cocktailsDB.get(id);
        if (existing == null) {
            view.showMessage("Коктейль с таким ID не найден.");
            return;
        }

        ClassicCocktail updated = view.inputCocktailData(ingredientsDB.getAll());

        updated.setId(id);

        cocktailsDB.update(id, updated);
        cocktailsDB.save();
        logger.log("Обновлен коктейль с ID " + id);
        view.showMessage("Коктейль обновлен.");
    }

    private void deleteCocktail() throws IOException {
        int id = view.getUserInputInt("Введите ID коктейля для удаления: ");
        boolean removed = cocktailsDB.delete(id);
        if (removed) {
            cocktailsDB.save();
            logger.log("Удалён коктейль с ID " + id);
            view.showMessage("Коктейль удалён.");
        } else {
            view.showMessage("Коктейль с таким ID не найден.");
        }
    }

    private void listCocktails() {
        view.showCocktailsList(cocktailsDB.getAll());
    }

    private void manageIngredientsMenu() {
        boolean back = false;
        while (!back) {
            view.showIngredientsMenu();
            int choice = view.getUserInputInt("Выберите действие с ингредиентами: ");
            try {
                switch (choice) {
                    case 1:
                        addIngredient();
                        break;
                    case 2:
                        updateIngredient();
                        break;
                    case 3:
                        deleteIngredient();
                        break;
                    case 4:
                        listIngredients();
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        view.showMessage("Некорректный выбор.");
                }
            } catch (IOException e) {
                logger.logError("Ошибка работы с базой ингредиентов: " + e.getMessage());
                view.showMessage("Произошла ошибка при работе с базой ингредиентов.");
            }
        }
    }

    private void addIngredient() throws IOException {
        Ingredient ingredient = view.inputIngredientData();
        int id = ingredientsDB.add(ingredient);
        ingredientsDB.save();
        logger.log("Добавлен ингредиент с ID " + id);
        view.showMessage("Ингредиент добавлен с ID " + id);
    }

    private void updateIngredient() throws IOException {
        int id = view.getUserInputInt("Введите ID ингредиента для изменения: ");
        Ingredient existing = ingredientsDB.get(id);
        if (existing == null) {
            view.showMessage("Ингредиент с таким ID не найден.");
            return;
        }
        Ingredient updated = view.inputIngredientData();
        ingredientsDB.update(id, updated);
        ingredientsDB.save();
        logger.log("Обновлен ингредиент с ID " + id);
        view.showMessage("Ингредиент обновлен.");
    }

    private void deleteIngredient() throws IOException {
        int id = view.getUserInputInt("Введите ID ингредиента для удаления: ");
        boolean removed = ingredientsDB.delete(id);
        if (removed) {
            ingredientsDB.save();
            logger.log("Удалён ингредиент с ID " + id);
            view.showMessage("Ингредиент удалён.");
        } else {
            view.showMessage("Ингредиент с таким ID не найден.");
        }
    }

    private void listIngredients() {
        view.showIngredientsList(ingredientsDB.getAll());
    }
}
