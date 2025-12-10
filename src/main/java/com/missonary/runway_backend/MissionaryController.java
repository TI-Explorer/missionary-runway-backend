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

@RestController
@RequestMapping("/missionaries")
@CrossOrigin(origins = "http://localhost:5173")

public class MissionaryController {
    private final MissionaryRepository repository;

    
    public MissionaryController(MissionaryRepository repository) {
        this.repository = repository;
    }

    
    @GetMapping
    public List<Missionary> getAllMissionaries() {
        return repository.findAll();
    }

    
    @PostMapping
    public Missionary addMissionary(@RequestBody Missionary newMissionary) {
        return repository.save(newMissionary);
    }
}
