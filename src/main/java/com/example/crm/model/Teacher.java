package com.example.crm.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "teachers")
@Data
public class Teacher {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String lastName;
    private String firstName;
    private String middleName;
    private String birthDate;
    private String disciplines;
    private String education;
    private String level; // Наприклад: Junior, Middle, Senior
    private String cooperation; // Співпраця
    private String schedule;    // Графік
    private String studioAddress;

}