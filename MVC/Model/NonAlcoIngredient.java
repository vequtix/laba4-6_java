package MVC.Model;

public class NonAlcoIngredient extends Ingredient {
    private String type;

        public NonAlcoIngredient(String name, double volumeML) {
            super(name, volumeML);
        }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

        @Override
        public double getAlcoholPercent() {
            return 0.0;
        }
    }
