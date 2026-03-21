package lr5.model.cargo;

public class Cargo {
    public static class CargoBuilder {
        private Cargo result = new Cargo();

        public CargoBuilder reset() {
            result = new Cargo();
            return this;
        }

        public CargoBuilder name(String name) {
            result.setName(name);
            return this;
        }

        public CargoBuilder weight(double weight) {
            result.setWeight(weight);
            return this;
        }

        public CargoBuilder cost(double cost) {
            result.setCost(cost);
            return this;
        }

        public Cargo build() {
            return result;
        }
    }

    private String name;
    private double weight;
    private double cost;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    public static CargoBuilder builder() {
        return new CargoBuilder();
    }
}
