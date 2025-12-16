package MVC.Model;
import Persistence.Identifiable;

import java.util.List;

public class ClassicCocktail extends BaseCocktail implements Identifiable {
    private int id;
    private String name;
    private List<CocktailStep> recipe;
    private String author;
    private String description;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public ClassicCocktail(String name, List<CocktailStep> recipe) {
        this.name = name;
        this.recipe = recipe;
    }

    @Override
    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public List<CocktailStep> getRecipe() {
        return this.recipe;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
