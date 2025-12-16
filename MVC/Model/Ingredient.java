package MVC.Model;
import Persistence.Identifiable;

public abstract class Ingredient implements Identifiable {
    private int id;

    protected String name;
    private String type;
    protected double volumeML;
    protected String author;
    private String description;

    public Ingredient(String name, double volumeML) {
        this.name = name;
        this.volumeML = volumeML;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getVolumeML() { return volumeML; }
    public void setVolume(double volume) { this.volumeML = volume; }
    public void setAuthor(String author) { this.author = author; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public abstract double getAlcoholPercent();
}
