package com.arasmo.carrentalsales.carrentalsale_service.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arasmo.carrentalsales.carrentalsale_service.dto.StateDto;
import com.arasmo.carrentalsales.carrentalsale_service.service.StateService;

import lombok.AllArgsConstructor;

@RestController
@AllArgsConstructor
@RequestMapping("/api/states")
public class StateController {
    private final StateService stateService;

    @GetMapping
    public List<StateDto> getAllStates(){
        return stateService.getAllStates();
    }

}
