package com.arasmo.carrentalsales.carrentalsale_service.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arasmo.carrentalsales.carrentalsale_service.dto.CityDto;
import com.arasmo.carrentalsales.carrentalsale_service.entity.City;
import com.arasmo.carrentalsales.carrentalsale_service.repository.CityRepository;
import com.arasmo.carrentalsales.carrentalsale_service.service.CityService;

@Service
public class CityServiceImpl implements CityService {
    @Autowired
    private CityRepository cityRepository;

    @Override
    public List<CityDto> getCitiesByState(Long stateId) {
        return cityRepository.findAll().stream()
                .filter(c -> c.getState().getId().equals(stateId))
                .map(c -> new CityDto(c.getId(), c.getName(), c.getState().getId()))
                .collect(Collectors.toList());
    }

     @Override
    public List<CityDto> getAllCities() {
        return cityRepository.findAll().stream()
                .map(c -> new CityDto(c.getId(), c.getName(), c.getState().getId()))
                .collect(Collectors.toList());
    }

    private CityDto convertToDto(City city) {
        return new CityDto(city.getId(), city.getName(), city.getState().getId());
    }

}
