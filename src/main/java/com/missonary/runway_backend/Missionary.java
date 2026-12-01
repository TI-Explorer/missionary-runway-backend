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

//this tells springboot that this is a table in the database
@Entity
@Data

public class Missionary {
    
    //these tell springboot that the id is the primary key and that it needs to
    //auto increment 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    
    //unique variable for primary key
    private Long id;
    
    
    private String firstName;
    private String lastName;
    private Integer currencyIndex; //used for calcuating currecny conversion
    private Double monthlyCostIndex; //how much it costs to live each month
    private Double currentBalance; //how much money the missionary has
    
    //there are many missionaries in one region
    @ManyToOne
    @JoinColumn(name = "region_id")
    private Region region;
}
