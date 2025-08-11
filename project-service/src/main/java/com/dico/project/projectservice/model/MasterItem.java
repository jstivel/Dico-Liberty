package com.dico.project.projectservice.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@Entity
@NoArgsConstructor
@Table(name = "master_items")
public class MasterItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String item;
    private String category; // "MATERIAL" o "OBRA CIVIL"
    private String description;
    private BigDecimal price;
}