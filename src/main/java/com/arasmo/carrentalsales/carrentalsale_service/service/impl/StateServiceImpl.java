package com.arasmo.carrentalsales.carrentalsale_service.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arasmo.carrentalsales.carrentalsale_service.dto.StateDto;
import com.arasmo.carrentalsales.carrentalsale_service.repository.StateRepository;
import com.arasmo.carrentalsales.carrentalsale_service.service.StateService;

@Service
public class StateServiceImpl implements StateService{
    @Autowired
    private StateRepository stateRepository;

    @Override
    public List<StateDto> getAllStates() {
        return stateRepository.findAll()
                .stream()
                .map(state -> new StateDto(state.getId(), state.getName()))
                .collect(Collectors.toList());
    }

}
