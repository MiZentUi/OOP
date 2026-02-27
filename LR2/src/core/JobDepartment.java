package core;

import models.Employee;

import java.util.ArrayList;
import java.util.List;

public class JobDepartment {
    private final List<Employee> employees;

    public JobDepartment() {
        this.employees = new ArrayList<>();
    }

    public List<Employee> getEmployees() {
        return employees;
    }

    public void hire(List<Employee> newEmployees) {
        employees.addAll(newEmployees);
        BlackBox.log(new BlackBox.Record<>("Hired", newEmployees.toString()));
    }

    public void paySalariesByJobTitle(double salary) {
        employees.forEach(e -> e.paySalaries(salary * e.getJobTitle().length() / 10));
    }
}
