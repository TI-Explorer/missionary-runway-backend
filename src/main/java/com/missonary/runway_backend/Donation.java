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
import java.time.LocalDate;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Donation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    
    private Long id;

    private String donorName;
    private Double amount;
    private LocalDate dateReceived;

    
    @ManyToOne
    @JoinColumn(name = "donor_id")
    private Donor donor;
    
    
    @ManyToOne
    @JoinColumn(name = "missionary_id", nullable = false)
    private Missionary missionary;
    
    public Donation(double yearlyPledge, boolean isYearly) {
        if (isYearly) {
            // Calculation using Division
            this.amount = yearlyPledge / 12.0; 
        } else {
            // Calculation using Multiplication (identity)
            this.amount = yearlyPledge * 1.0;
        }
        this.dateReceived = LocalDate.now();
    }
}
