package com.example.crm.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "generalFinance")
@Data

public class GeneralFinance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String studentName;

    private String referenceNumber;

    private String paymentDate;

    private String paymentTime;

    private BigDecimal amount;

    private String disciplenes;

    private String payerName;

    private String comment;


}
