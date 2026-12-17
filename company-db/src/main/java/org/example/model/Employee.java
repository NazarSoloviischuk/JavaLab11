package org.example.model;

public record Employee(int id, String lastName, String firstName, String position,
                       int departmentId, String departmentName) {
}
