package Persistence;

import MVC.Model.AlcoIngredient;
import MVC.Model.Ingredient;
import MVC.Model.NonAlcoIngredient;

public class IngredientSerializer implements DatabaseManager.ObjectSerializer<Ingredient> {

    private static final String DELIMITER = ";";

    @Override
    public String serialize(Ingredient item) {
        StringBuilder sb = new StringBuilder();

        sb.append(item.getId()).append(DELIMITER);
        sb.append(item.getName()).append(DELIMITER);
        sb.append(item.getType()).append(DELIMITER);
        sb.append(item.getVolumeML()).append(DELIMITER);

        if (item instanceof AlcoIngredient) {
            sb.append(((AlcoIngredient) item).getAlcoholPercent());
        } else {
            sb.append("0.0");
        }
        return sb.toString();
    }

    @Override
    public Ingredient deserialize(String text) {
        text = text.trim();
        if (text.isEmpty()) return null;

        String[] parts = text.split(DELIMITER);
        if (parts.length < 5) return null;

        try {
            int id = Integer.parseInt(parts[0].trim());
            String name = parts[1].trim();
            String type = parts[2].trim();
            double volume = Double.parseDouble(parts[3].trim());
            double alcohol = Double.parseDouble(parts[4].trim());

            Ingredient ingredient;

            if (type.equalsIgnoreCase("алкогольный")) {
                ingredient = new AlcoIngredient(name, volume, alcohol);
                ingredient.setType("алкогольный");
            } else {
                ingredient = new NonAlcoIngredient(name, volume);
                ingredient.setType("безалкогольный");
            }

            ingredient.setId(id);
            return ingredient;

        } catch (NumberFormatException e) {
            e.printStackTrace();
            return null;
        }
    }
}
