package com.arasmo.carrentalsales.carrentalsale_service.service.impl;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.arasmo.carrentalsales.carrentalsale_service.dto.HosterDocumentsRequest;
import com.arasmo.carrentalsales.carrentalsale_service.dto.HosterRequest;
import com.arasmo.carrentalsales.carrentalsale_service.dto.HosterResponse;
import com.arasmo.carrentalsales.carrentalsale_service.dto.HosterStatusRequest;
import com.arasmo.carrentalsales.carrentalsale_service.entity.*;
import com.arasmo.carrentalsales.carrentalsale_service.repository.*;
import com.arasmo.carrentalsales.carrentalsale_service.service.HosterService;
import com.arasmo.carrentalsales.carrentalsale_service.service.S3Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class HosterServiceImpl implements HosterService {

    private final HosterRepository hosterRepository;
    private final UserRepository userRepository;
    private final StateRepository stateRepository;
    private final CityRepository cityRepository;
    private final S3Service s3Service;

    // ✅ CREATE HOSTER
    @Override
    public HosterResponse createHoster(HosterRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (hosterRepository.existsByUserId(request.getUserId())) {
            throw new RuntimeException("Hoster details already submitted");
        }

        State state = stateRepository.findById(request.getStateId())
                .orElseThrow(() -> new RuntimeException("State not found"));

        City city = cityRepository.findById(request.getCityId())
                .orElseThrow(() -> new RuntimeException("City not found"));

        Hoster hoster = Hoster.builder()
                .user(user)
                .name(request.getName())
                .mobile(user.getMobile())
                .email(user.getEmail())
                .alternateMobile(request.getAlternateMobile())
                .address(request.getAddress())
                .state(state)
                .city(city)
                .pincode(request.getPincode())
                .aadharNumber(request.getAadharNumber())
                .panNumber(request.getPanNumber())
                .build();

        Hoster savedHoster = hosterRepository.save(hoster);
        return mapToResponse(savedHoster);
    }

    // ✅ UPLOAD DOCUMENTS
    @Override
    public void uploadDocuments(Long userId, HosterDocumentsRequest docs) {
        Hoster hoster = hosterRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Hoster not found for userId " + userId));

        try {
            if (docs.getAadharFrontPic() != null) {
                hoster.setAadharFrontPic(s3Service.uploadFile(docs.getAadharFrontPic(), userId, "aadhar_front"));
            }
            if (docs.getAadharBackPic() != null) {
                hoster.setAadharBackPic(s3Service.uploadFile(docs.getAadharBackPic(), userId, "aadhar_back"));
            }
            if (docs.getPancardPic() != null) {
                hoster.setPancardPic(s3Service.uploadFile(docs.getPancardPic(), userId, "pan_card"));
            }
            if (docs.getProfilePic() != null) {
                hoster.setProfilePic(s3Service.uploadFile(docs.getProfilePic(), userId, "profile_photo"));
            }

            hosterRepository.save(hoster);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload hoster documents: " + e.getMessage(), e);
        }
    }

    // ✅ GET HOSTER BY USER ID
    @Override
    public HosterResponse getHosterByUserId(Long userId) {
        Hoster hoster = hosterRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Hoster not found for userId " + userId));
        return mapToResponse(hoster);
    }

    // ✅ GET HOSTER BY ID
    @Override
    public HosterResponse getHosterById(Long id) {
        Hoster hoster = hosterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hoster not found with ID: " + id));
        return mapToResponse(hoster);
    }

    // ✅ GET ALL HOSTERS (Optimized - with state/city names)
    @Override
    public List<HosterResponse> getAllHosters() {
        List<Hoster> hosters = hosterRepository.findAll();

        if (hosters.isEmpty())
            return Collections.emptyList();

        // 🔥 Fetch states & cities once to avoid N+1 problem
        Map<Long, String> stateMap = stateRepository.findAll()
                .stream()
                .collect(Collectors.toMap(State::getId, State::getName));

        Map<Long, String> cityMap = cityRepository.findAll()
                .stream()
                .collect(Collectors.toMap(City::getId, City::getName));

        return hosters.stream()
                .map(h -> mapToResponse(h, stateMap, cityMap))
                .collect(Collectors.toList());
    }

    // ✅ UPDATE HOSTER
    @Override
    public HosterResponse updateHoster(Long id, HosterRequest request, HosterDocumentsRequest docs) {
        Hoster hoster = hosterRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hoster not found for ID: " + id));

        if (request.getName() != null)
            hoster.setName(request.getName());
        if (request.getAlternateMobile() != null)
            hoster.setAlternateMobile(request.getAlternateMobile());
        if (request.getAddress() != null)
            hoster.setAddress(request.getAddress());
        if (request.getPincode() != null)
            hoster.setPincode(request.getPincode());
        if (request.getAadharNumber() != null)
            hoster.setAadharNumber(request.getAadharNumber());
        if (request.getPanNumber() != null)
            hoster.setPanNumber(request.getPanNumber());

        if (request.getCityId() != null) {
            City city = cityRepository.findById(request.getCityId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "City not found"));
            hoster.setCity(city);
        }

        if (request.getStateId() != null) {
            State state = stateRepository.findById(request.getStateId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "State not found"));
            hoster.setState(state);
        }

        try {
            if (docs.getAadharFrontPic() != null) {
                hoster.setAadharFrontPic(
                        s3Service.uploadFile(docs.getAadharFrontPic(), hoster.getUser().getId(), "aadhar_front"));
            }
            if (docs.getAadharBackPic() != null) {
                hoster.setAadharBackPic(
                        s3Service.uploadFile(docs.getAadharBackPic(), hoster.getUser().getId(), "aadhar_back"));
            }
            if (docs.getPancardPic() != null) {
                hoster.setPancardPic(s3Service.uploadFile(docs.getPancardPic(), hoster.getUser().getId(), "pan_card"));
            }
            if (docs.getProfilePic() != null) {
                hoster.setProfilePic(
                        s3Service.uploadFile(docs.getProfilePic(), hoster.getUser().getId(), "profile_photo"));
            }
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to upload documents", e);
        }

        return mapToResponse(hosterRepository.save(hoster));
    }

    // ✅ DELETE HOSTER
    @Override
    public void deleteHoster(Long id) {
        Hoster hoster = hosterRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hoster not found"));
        hosterRepository.delete(hoster);
    }

    // ✅ MAPPING LOGIC — Single Hoster
    private HosterResponse mapToResponse(Hoster hoster) {
        return mapToResponse(hoster, Map.of(), Map.of());
    }

    // ✅ MAPPING LOGIC — With Cached State/City Maps
    private HosterResponse mapToResponse(Hoster hoster, Map<Long, String> stateMap, Map<Long, String> cityMap) {
        Long stateId = hoster.getState() != null ? hoster.getState().getId() : null;
        Long cityId = hoster.getCity() != null ? hoster.getCity().getId() : null;

        return HosterResponse.builder()
                .id(hoster.getId())
                .userId(hoster.getUser() != null ? hoster.getUser().getId() : null)
                .name(hoster.getName())
                .email(hoster.getEmail())
                .mobile(hoster.getMobile())
                .alternateMobile(hoster.getAlternateMobile())
                .address(hoster.getAddress())
                .stateId(stateId)
                .stateName(
                        stateMap.getOrDefault(stateId, hoster.getState() != null ? hoster.getState().getName() : null))
                .cityId(cityId)
                .cityName(cityMap.getOrDefault(cityId, hoster.getCity() != null ? hoster.getCity().getName() : null))
                .pincode(hoster.getPincode())
                .aadharNumber(hoster.getAadharNumber())
                .aadharFrontPic(hoster.getAadharFrontPic())
                .aadharBackPic(hoster.getAadharBackPic())
                .panNumber(hoster.getPanNumber())
                .pancardPic(hoster.getPancardPic()) 
                .profilePic(hoster.getProfilePic())
                .approvalStatus(hoster.getApprovalStatus().name())
                .hosterStatus(hoster.getHosterStatus().name())
                .build();
    }

    // Update Approval Status
    @Override
    public HosterResponse updateHosterStatus(Long id, HosterStatusRequest hosterStatusRequest) {
        Hoster hoster = hosterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hoster not found" + id));
        if (hosterStatusRequest.getApprovalStatus() != null) {
            hoster.setApprovalStatus(hosterStatusRequest.getApprovalStatus());
        }
        if (hosterStatusRequest.getHosterStatus() != null) {
            hoster.setHosterStatus(hosterStatusRequest.getHosterStatus());
        }
        if (hosterStatusRequest.getValidationNotes() != null) {
            hoster.setValidationNotes(hosterStatusRequest.getValidationNotes());
        }
        Hoster updated = hosterRepository.save(hoster);
        return mapToResponse(updated);
    }
}
