package models.assets;

public class Share implements Asset {
    @Override
    public double getDayRatio() {
        return 0.0215;
    }

    @Override
    public String toString() {
        return "Share";
    }
}
