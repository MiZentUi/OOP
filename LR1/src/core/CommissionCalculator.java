package core;

public class CommissionCalculator {
    private final static double PERCENT = 0.1;

    public static double getCommission(double amount) {
        return amount * PERCENT;
    }
}
