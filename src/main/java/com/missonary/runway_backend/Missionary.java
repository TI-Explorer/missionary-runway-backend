/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.missonary.runway_backend;

/**
 *
 * @author eman
 */

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data

public class Missionary {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String firstName;
    private String lastName;
    private Integer currencyIndex;
    private Double monthlyCostIndex;
    private Double currentBalance;
    
    @ManyToOne
    @JoinColumn(name = "region_id")
    private Region region;
}
