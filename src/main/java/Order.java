import java.util.List;

public class Order {
    private List<String> ingredients;

    public Order() {
    }

    public Order(List<String> ingredients) {
        this.ingredients = ingredients;
    }

    public List<String> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<String> ingredients) {
        this.ingredients = ingredients;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private List<String> ingredients;

        public Builder ingredients(List<String> ingredients) {
            this.ingredients = ingredients;
            return this;
        }

        public Order build() {
            return new Order(ingredients);
        }
    }
}