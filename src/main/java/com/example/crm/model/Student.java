package com.example.crm.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "students")
@Data // усі get- і set- методи
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String lastName;            // Прізвище
    private String firstName;           // Імʼя
    private String middleName;          // По-батькові
    private String phone;               // Контактний телефон
    private String disciplines;         // Дисципліни
    private String teacher;             // Викладач
    private String loyalty;             // Лояльність
    private String preferredSchedule;   // Бажаний графік (замість studentClass)
    private String birthDate;           // Дата народження
    private String representativeName;  // ПІБ представника
    private String leadSource;          // Джерело звернення
    private String email;               // E-mail


    public String getPreferredSchedule() {
        return preferredSchedule;
    }

    public void setPreferredSchedule(String preferredSchedule) {
        this.preferredSchedule = preferredSchedule;
    }


}