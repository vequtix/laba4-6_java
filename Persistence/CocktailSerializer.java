package Persistence;

import MVC.Model.*;
import java.util.ArrayList;
import java.util.List;

public class CocktailSerializer implements DatabaseManager.ObjectSerializer<ClassicCocktail> {

    private static final String DELIMITER = ";";
    private static final String STEP_DELIMITER = "#";

    @Override
    public String serialize(ClassicCocktail item) {
        StringBuilder sb = new StringBuilder();

        sb.append(item.getId()).append(DELIMITER);
        sb.append(item.getName()).append(DELIMITER);
        sb.append(item.getAuthor()).append(DELIMITER);
        sb.append(item.getDescription()).append(DELIMITER);

        List<CocktailStep> recipe = item.getRecipe();
        if (recipe == null) {
            sb.append(0);
        } else {
            sb.append(recipe.size());
            for (CocktailStep step : recipe) {
                sb.append(DELIMITER);
                // Формат: ACTION#IngType#IngName#Vol#Alc
                sb.append(step.getAction().name()).append(STEP_DELIMITER);

                Ingredient ing = step.getIngredient();
                if (ing != null) {
                    sb.append(ing.getType()).append(STEP_DELIMITER);
                    sb.append(ing.getName()).append(STEP_DELIMITER);
                    sb.append(ing.getVolumeML()).append(STEP_DELIMITER);
                    sb.append(ing.getAlcoholPercent());
                } else {
                    sb.append("null");
                }
            }
        }

        return sb.toString();
    }

    @Override
    public ClassicCocktail deserialize(String text) {
        String[] parts = text.split(DELIMITER);
        if (parts.length < 5) return null;

        try {
            int id = Integer.parseInt(parts[0]);
            String name = parts[1];
            String author = parts[2];
            String description = parts[3];
            int stepCount = Integer.parseInt(parts[4]);

            List<CocktailStep> recipe = new ArrayList<>();

            for (int i = 0; i < stepCount; i++) {
                if (5 + i >= parts.length) break;

                String stepStr = parts[5 + i];
                String[] stepParts = stepStr.split(STEP_DELIMITER);

                Action action = Action.valueOf(stepParts[0]);
                Ingredient ingredient = null;

                if (stepParts.length > 1 && !stepParts[1].equals("null")) {
                    String type = stepParts[1];
                    String ingName = stepParts[2];
                    double vol = Double.parseDouble(stepParts[3]);
                    double alc = Double.parseDouble(stepParts[4]);

                    if (type.equalsIgnoreCase("алкогольный")) {
                        ingredient = new AlcoIngredient(ingName, vol, alc);
                        ingredient.setType("алкогольный");
                    } else {
                        ingredient = new NonAlcoIngredient(ingName, vol);
                        ingredient.setType("безалкогольный");
                    }
                }

                recipe.add(new CocktailStep(action, ingredient));
            }

            ClassicCocktail cocktail = new ClassicCocktail(name, recipe);
            cocktail.setId(id);
            cocktail.setAuthor(author);
            cocktail.setDescription(description);

            return cocktail;

        } catch (Exception e) {
            System.err.println("Ошибка при разборе коктейля: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
