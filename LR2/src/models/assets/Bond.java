package assets;

public class Bond implements IAsset {
    @Override
    public double getDayRatio() {
        return 0.148 / 365;
    }

    @Override
    public String toString() {
        return "Bond";
    }
}
