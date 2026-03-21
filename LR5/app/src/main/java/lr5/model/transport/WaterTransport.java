package lr5.model.transport;

public class WaterTransport implements Transport {
    private String name;
    private double overheads;
    private double speed;

    public WaterTransport(String name, double overheads, double speed) {
        this.name = name;
        this.overheads = overheads;
        this.speed = speed;
    }

    public String getName() {
        return name;
    }

    public double getOverheads() {
        return overheads;
    }

    public double getSpeed() {
        return speed;
    }

    @Override
    public String getType() {
        return "water";
    }
}
