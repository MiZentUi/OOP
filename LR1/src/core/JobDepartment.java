package core;

import models.Employee;

import java.util.ArrayList;
import java.util.List;

public class JobDepartment {
    private final String name;
    private int employeesCount;
    private int vacancyCount;

    public JobDepartment(String name) {
        this.name = name;
        employeesCount = 0;
        vacancyCount = 0;
    }

    public String getName() {
        return name;
    }

    public int getEmployeesCount() {
        return employeesCount;
    }

    public int getVacancyCount() {
        return vacancyCount;
    }

    public void addVacancy() {
        vacancyCount++;
    }

    public void hire(List<Employee> employees) {
        employeesCount += employees.size();
        BlackBox.log("[Hired] | JobDepartment: " + name + " employees count" + employees.size());
    }

    public void paySalariesByJobTitle(List<Employee> employees, double salary) {
        employees.forEach(e -> e.paySalaries(salary * e.getJobTitle().length() / 10));
    }
}
