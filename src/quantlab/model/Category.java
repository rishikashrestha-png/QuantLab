package quantlab.model;

public class Category {
    private String name;

    public Category(String name) {
        this.name = name == null ? "" : name.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? "" : name.trim();
    }

    @Override
    public String toString() {
        return name;
    }
}