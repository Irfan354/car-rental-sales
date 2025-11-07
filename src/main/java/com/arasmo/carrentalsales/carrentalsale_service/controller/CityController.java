package com.arasmo.carrentalsales.carrentalsale_service.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arasmo.carrentalsales.carrentalsale_service.dto.CityDto;
import com.arasmo.carrentalsales.carrentalsale_service.service.CityService;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/cities")
@AllArgsConstructor
public class CityController {
    private final CityService cityService;

    @GetMapping("/state/{stateId}")
    public List<CityDto> getCitiesByState(@PathVariable Long stateId){
        return cityService.getCitiesByState(stateId);
    }

    @GetMapping
    public List<CityDto> getAllCities(){
        return cityService.getAllCities();
    }

}
