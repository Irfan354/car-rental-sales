package com.arasmo.carrentalsales.carrentalsale_service.service;

import java.util.List;

import com.arasmo.carrentalsales.carrentalsale_service.dto.CityDto;

public interface CityService {
    List<CityDto> getCitiesByState(Long state_id);

    List<CityDto> getAllCities();
}
