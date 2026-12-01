/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.missonary.runway_backend;

/**
 *
 * @author eman
 */

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

//this repository gives access to previously made database functions
@Repository
public interface DonationRepository extends JpaRepository<Donation, Long> {
    List<Donation> findByMissionaryId(Long missionaryId);
}
