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
import java.util.Optional;

//api controller for passing information from the front end to the back end
@RestController
@RequestMapping("/missionaries")
@CrossOrigin(origins = "http://localhost:5173") //this allows for the vue js to connect

public class MissionaryController {
    private final MissionaryRepository repository;
    private final RunwayService runwayService; 
    
    //constructor injection that spring boot needs
    public MissionaryController(MissionaryRepository repository, RunwayService runwayService) {
        this.repository = repository;
        this.runwayService = runwayService;
    }

    //the get function for getting the list of missionaries
    @GetMapping
    public List<Missionary> getAllMissionaries() {
        return repository.findAll();
    }

    //saves new missionary to the db 
    @PostMapping
    public Missionary addMissionary(@RequestBody Missionary newMissionary) {
        return repository.save(newMissionary);
    }
    
    //front end will call this to get the runway for the missionaries
    @GetMapping("/{id}/runway")
    public int getRunway(@PathVariable Long id){
        Optional<Missionary> missionaryOpt = repository.findById(id);
        if(missionaryOpt.isPresent()){
            return runwayService.calculateMonthsRemaining(missionaryOpt.get());
        }
        else{
            return -1;
        }
    } 
}
