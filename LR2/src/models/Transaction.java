package models;

public record Transaction<T>(T source, T destination, double amount) {
    @Override
    public String toString() {
        return "Transaction{" +
                "source=" + source +
                ", destination=" + destination +
                ", amount=" + amount +
                '}';
    }
}
