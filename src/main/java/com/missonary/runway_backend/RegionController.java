/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.missonary.runway_backend;

/**
 *
 * @author eman
 */
import org.springframework.web.bind.annotation.*;
import java.util.List;

//this simply exists to be able to dynamically get the regions for the create new missionary page
@RestController
@RequestMapping("/regions")
@CrossOrigin(origins = "http://localhost:5173") //allows for connecting to vue front end
public class RegionController {
    private final RegionRepository repository;

    public RegionController(RegionRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Region> getAllRegions() {
        return repository.findAll();
    }
}
