package models.assets;

public class Currency implements Asset {
    @Override
    public double getDayRatio() {
        return 0.01 / 365;
    }

    @Override
    public String toString() {
        return "Currency";
    }
}
