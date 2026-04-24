package com.example.crm.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "inventory")
@Data
public class Inventory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String address;         // Адреса
    private String roomNumber;      // Номер аудиторії
    private String inventoryNumber; // Інвентарний номер
    private String name;            // Найменування
    private String serialNumber;    // Серія/номер
    private String comment;         // Коментар
}