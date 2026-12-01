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

//this interface extends a repository so we have access to premade functions useful for 
//performing database actions like inserting new data or updating columns
@Repository
public interface CurrencyRepository extends JpaRepository<Currency, Long> {
    
}
