package MVC;
import MVC.Model.*;
import Persistence.*;
import Util.*;
import Main.*;

import java.util.Collection;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;

public class View {
    private Scanner scanner = new Scanner(System.in);

    public void showMainMenu(String username, String group) {
        System.out.println("Меню:");
        printSeparator();
        System.out.println("1. Управление коктейлями");
        printSeparator();
        System.out.println("2. Управление ингредиентами");
        printSeparator();
        System.out.println("0. Выход");
        printSeparator();
    }

    public void showCocktailsMenu() {
        System.out.println("\nМеню коктейлей:");
        printSeparator();
        System.out.println("1. Добавить коктейль");
        printSeparator();
        System.out.println("2. Изменить коктейль");
        printSeparator();
        System.out.println("3. Удалить коктейль");
        printSeparator();
        System.out.println("4. Просмотр коктейлей");
        printSeparator();
        System.out.println("0. Назад");
        printSeparator();
    }

    public void showIngredientsMenu() {
        System.out.println("\nМеню ингредиентов:");
        printSeparator();
        System.out.println("1. Добавить ингредиент");
        printSeparator();
        System.out.println("2. Изменить ингредиент");
        printSeparator();
        System.out.println("3. Удалить ингредиент");
        printSeparator();
        System.out.println("4. Просмотр ингредиентов");
        printSeparator();
        System.out.println("0. Назад");
        printSeparator();
    }

    public int getUserInputInt(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.println("Пожалуйста, введите число.");
            scanner.next();
            System.out.print(prompt);
        }
        int input = scanner.nextInt();
        scanner.nextLine(); // очистка буфера
        return input;
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    public ClassicCocktail inputCocktailData(Collection<Ingredient> availableIngredients) {
        System.out.print("Введите название коктейля: ");
        String name = scanner.nextLine();

        System.out.print("Введите автора: ");
        String author = scanner.nextLine();

        System.out.print("Введите описание: ");
        String description = scanner.nextLine();

        List<CocktailStep> steps = new ArrayList<>();
        boolean addingSteps = true;

        System.out.println("\n--- Создание рецепта (добавление шагов) ---");
        while (addingSteps) {
            System.out.println("\nВыберите действие:");
            System.out.println("1. POUR (Налить)");
            System.out.println("2. STIR (Размешать)");
            System.out.println("3. SHAKE (Взболтать)");
            System.out.println("4. ADD (Добавить)");
            System.out.println("5. WAIT (Подождать)");
            System.out.println("0. Завершить создание");

            int choice = getUserInputInt("Ваш выбор: ");

            if (choice == 0) {
                addingSteps = false;
                continue;
            }

            Action action = null;
            switch (choice) {
                case 1: action = Action.POUR; break;
                case 2: action = Action.STIR; break;
                case 3: action = Action.SHAKE; break;
                case 4: action = Action.ADD; break;
                case 5: action = Action.WAIT; break;
                default: System.out.println("Неверный выбор."); continue;
            }

            // Шаги для POUR и ADD
            Ingredient selectedIngredient = null;
            if (action == Action.POUR || action == Action.ADD) {
                System.out.println("Доступные ингредиенты:");
                showIngredientsList(availableIngredients);

                System.out.print("Введите ID ингредиента (или 0, если без ингредиента): ");
                int ingId = getUserInputInt("");

                if (ingId != 0) {
                    selectedIngredient = findIngredientById(availableIngredients, ingId);
                    if (selectedIngredient == null) {
                        System.out.println("Ингредиент с ID " + ingId + " не найден. Шаг будет добавлен без ингредиента.");
                    }
                }
            }

            steps.add(new CocktailStep(action, selectedIngredient));
            System.out.println("Шаг добавлен.");
        }

        ClassicCocktail cocktail = new ClassicCocktail(name, steps);
        cocktail.setAuthor(author);
        cocktail.setDescription(description);

        // Расчет объема и крепости
        double totalVolume = 0;
        for (CocktailStep step : steps) {
            if (step.getIngredient() != null) {
                totalVolume += step.getIngredient().getVolumeML();
            }
        }
        double strength = cocktail.calculateStrength();

        System.out.println("\nКоктейль создан!");
        System.out.printf("Общий объем: %.1f мл\n", totalVolume);
        System.out.printf("Крепость: %.1f%%\n", strength);

        return cocktail;
    }

    private Ingredient findIngredientById(Collection<Ingredient> ingredients, int id) {
        for (Ingredient ing : ingredients) {
            if (ing instanceof Identifiable && ((Identifiable)ing).getId() == id) {
                return ing;
            }
        }
        return null;
    }

    public Ingredient inputIngredientData() {
        System.out.print("Введите тип (алкогольный/безалкогольный): ");
        String type = scanner.nextLine().trim();

        System.out.print("Введите название ингредиента: ");
        String name = scanner.nextLine();

        System.out.print("Введите объем (мл): ");
        while (!scanner.hasNextDouble()) {
            System.out.println("Введите корректное числовое значение объема.");
            scanner.next();
        }
        double volume = scanner.nextDouble();
        scanner.nextLine();

        if (type.equalsIgnoreCase("алкогольный") || type.toLowerCase().startsWith("алк")) {
            System.out.print("Введите крепость (%): ");
            while (!scanner.hasNextDouble()) {
                System.out.println("Введите корректное числовое значение крепости.");
                scanner.next();
            }
            double alcoholPercent = scanner.nextDouble();
            scanner.nextLine();
            AlcoIngredient ing = new AlcoIngredient(name, volume, alcoholPercent);
            ing.setType("алкогольный");
            return ing;
        } else {
            NonAlcoIngredient ing = new NonAlcoIngredient(name, volume);
            ing.setType("безалкогольный");
            return ing;
        }
    }


    public void showCocktailsList(Collection<ClassicCocktail> cocktails) {
        System.out.println("\n=== Список коктейлей ===");
        if (cocktails.isEmpty()) {
            System.out.println("Список коктейлей пуст.");
            return;
        }

        for (ClassicCocktail c : cocktails) {
            System.out.println("ID: " + c.getId() + " | КОКТЕЙЛЬ: " + c.getName().toUpperCase());
            System.out.println("Автор: " + (c.getAuthor() != null ? c.getAuthor() : "Не указан"));
            System.out.println("Описание: " + (c.getDescription() != null ? c.getDescription() : "Нет описания"));

            double totalVolume = 0;
            if (c.getRecipe() != null) {
                for (CocktailStep step : c.getRecipe()) {
                    if (step.getIngredient() != null) {
                        totalVolume += step.getIngredient().getVolumeML();
                    }
                }
            }

            System.out.printf("Общий объем: %.1f мл | Итоговая крепость: %.1f%%\n",
                    totalVolume, c.calculateStrength());
            // ------------------------------------------------------------------------

            System.out.println("--- Рецепт приготовления ---");
            List<CocktailStep> steps = c.getRecipe();
            if (steps != null && !steps.isEmpty()) {
                int stepNum = 1;
                for (CocktailStep step : steps) {
                    StringBuilder stepStr = new StringBuilder();
                    stepStr.append(stepNum).append(". ").append(step.getAction().getDescription());

                    if (step.getIngredient() != null) {
                        stepStr.append(" -> ").append(step.getIngredient().getName());
                        stepStr.append(" (").append(step.getIngredient().getVolumeML()).append(" мл)");
                    }

                    System.out.println(stepStr.toString());
                    stepNum++;
                }
            } else {
                System.out.println("Рецепт отсутствует.");
            }
            System.out.println("=============================================");
        }
    }


    public void showIngredientsList(Collection<Ingredient> ingredients) {
        System.out.println("\n=== Список ингредиентов ===");
        if (ingredients.isEmpty()) {
            System.out.println("База ингредиентов пуста.");
            return;
        }

        for (Ingredient i : ingredients) {
            int id = (i instanceof Identifiable) ? ((Identifiable)i).getId() : 0;

            System.out.print(String.format("ID: %-3d | Название: %-15s | Тип: %-15s | Объем: %.0f мл",
                    id, i.getName(), i.getType(), i.getVolumeML()));

            if (i.getAlcoholPercent() > 0) {
                System.out.print(String.format(" | Крепость: %.1f%%", i.getAlcoholPercent()));
            }

            System.out.println();
            printSeparator();
        }
    }
    public void printSeparator() {
        System.out.println("---------------------------");
    }
}
