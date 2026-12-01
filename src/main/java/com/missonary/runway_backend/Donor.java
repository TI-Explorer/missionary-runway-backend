package com.missonary.runway_backend;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/**
 *
 * @author eman
 */

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;

//these tell springboot that this is a table in the database
@Entity
@Data

public class Donor {
    //these tell springboot that the id is the primary key and that springboot
    //should auto increment it 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    //donor information
    private String firstName;
    private String lastName;
    private String email;

    // One Donor gives many Donations
    @OneToMany(mappedBy = "donor")
    @JsonIgnore
    private List<Donation> donations;
}
