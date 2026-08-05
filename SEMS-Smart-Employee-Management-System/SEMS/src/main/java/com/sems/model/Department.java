package com.sems.model;

public class Department {

    private int departmentId;
    private String name;
    private String manager;

    public Department(int departmentId, String name, String manager) {
        this.departmentId = departmentId;
        this.name = name;
        this.manager = manager;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getManager() {
        return manager;
    }

    public void setManager(String manager) {
        this.manager = manager;
    }

    @Override
    public String toString() {
        return name;
    }
}
