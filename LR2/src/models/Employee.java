package models;

import core.BlackBox;

public class Employee {
    private final String name;
    private final String jobTitle;
    private double balance;

    public Employee(String name, String jobTitle) {
        this.name = name;
        this.jobTitle = jobTitle;
        balance = 0;
    }

    public String getName() {
        return name;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public double getBalance() {
        return balance;
    }

    public void paySalaries(double salary) {
        balance += salary;
        BlackBox.log(new BlackBox.Record<>("Salary", this.toString()));
    }

    @Override
    public String toString() {
        return "Employee{" +
                "key='" + name + '\'' +
                ", jobTitle='" + jobTitle + '\'' +
                ", balance=" + balance +
                '}';
    }
}
