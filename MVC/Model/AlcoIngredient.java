package MVC.Model;

public class AlcoIngredient extends Ingredient {
    private final double alcoholPercent;
    private String type;

    public AlcoIngredient(String name, double volumeML, double alcoholPercent) {
        super(name, volumeML);
        this.alcoholPercent = alcoholPercent;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    @Override
    public double getAlcoholPercent() {
        return this.alcoholPercent;
    }
}
