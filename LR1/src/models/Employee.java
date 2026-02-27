package models;

import core.BlackBox;

public class Employee {
    private String name;
    private String jobTitle;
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
        BlackBox.log("[Salary] | " + this);
    }

    @Override
    public String toString() {
        return "Employee{" +
                "name='" + name + '\'' +
                ", jobTitle='" + jobTitle + '\'' +
                ", balance=" + balance +
                '}';
    }
}
