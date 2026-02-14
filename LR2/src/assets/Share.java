package assets;

public class Share implements IAsset {
    @Override
    public double getDayRatio() {
        return 0.0215;
    }

    @Override
    public String toString() {
        return "Share";
    }
}
