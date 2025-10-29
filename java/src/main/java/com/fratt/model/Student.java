package com.fratt.model;

public class Student {
    private int id;
    private String roll;
    private String name;
    private String email;
    private String notes;

    public Student() {}

    public Student(String roll, String name, String email) {
        this.roll = roll;
        this.name = name;
        this.email = email;
    }

    public Student(int id, String roll, String name, String email, String notes) {
        this.id = id;
        this.roll = roll;
        this.name = name;
        this.email = email;
        this.notes = notes;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRoll() {
        return roll;
    }

    public void setRoll(String roll) {
        this.roll = roll;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", roll='" + roll + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", notes='" + notes + '\'' +
                '}';
    }
}