package Util;

import MVC.Model.AlcoIngredient;
import MVC.Model.ClassicCocktail;
import MVC.Model.Ingredient;

import java.util.ArrayList;

public class AutoTester {
    private Logger logger;

    public AutoTester(Logger logger) {
        this.logger = logger;
    }

    public void runTests() {
        logger.log("Запуск автотестов...");
        boolean allPassed = true;

        if (testAlcoIngredientCreation()) {
            logger.log("[OK] Тест создания AlcoIngredient пройден");
        } else {
            allPassed = false;
            logger.logError("[FAIL] Тест создания AlcoIngredient провален");
        }

        if (testCocktailLogic()) {
            logger.log("[OK] Тест логики Cocktail пройден");
        } else {
            allPassed = false;
            logger.logError("[FAIL] Тест логики Cocktail провален");
        }

        if (allPassed) {
            System.out.println("Все тесты прошли успешно.");
            logger.log("РЕЗУЛЬТАТ: УСПЕХ");
        } else {
            System.out.println("Некоторые тесты не прошли. См. лог.");
            logger.logError("РЕЗУЛЬТАТ: ОШИБКИ");
        }
    }

    private boolean testAlcoIngredientCreation() {
        try {
            String name = "Водка";
            double volume = 50;
            double strength = 40;
            AlcoIngredient vodka = new AlcoIngredient(name, volume, strength);

            // if (!vodka.getName().equals("Лабуба")) return false; //  ДЛЯ ПРОВАЛА АВТОТЕСТА
            if (!vodka.getName().equals(name)) return false; // Закомментить для провала автотеста
            if (vodka.getVolumeML() != volume) return false;
            if (vodka.getAlcoholPercent() != strength) return false;

            return true;
        } catch (Exception e) {
            logger.logError("Исключение в тесте ингредиента: " + e.getMessage());
            return false;
        }
    }

    private boolean testCocktailLogic() {
        try {
            ClassicCocktail mojito = new ClassicCocktail("Мохито", new ArrayList<>());
            if (!mojito.getName().equals("Мохито")) return false;

            return true;
        } catch (Exception e) {
            logger.logError("Исключение в тесте коктейля: " + e.getMessage());
            return false;
        }
    }
}
