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
@Table(name = "app_user")


public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String password; 
    private String role;     

    // Optional: Link a user to a specific missionary profile
    @OneToOne
    @JoinColumn(name = "missionary_id")
    private Missionary missionaryProfile;
}
