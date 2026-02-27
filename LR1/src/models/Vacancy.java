package models;

public class Vacancy {
    private final String name;
    private final double salary;

    public Vacancy(String name, double salary) {
        this.name = name;
        this.salary = salary;
    }

    public String getName() {
        return name;
    }

    public double getSalary() {
        return salary;
    }
}
