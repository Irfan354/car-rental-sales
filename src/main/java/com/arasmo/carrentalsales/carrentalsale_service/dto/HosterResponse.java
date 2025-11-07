package com.arasmo.carrentalsales.carrentalsale_service.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class HosterResponse {
    // all fields should return in response
    private Long id;
    private Long userId;
    private String name;
    private String email;
    private String mobile;
    private String alternateMobile;
    private String address;

    private Long stateId;
    private String stateName;
    private Long cityId;
    private String cityName;
    private String pincode;
    private String aadharNumber;
    private String aadharFrontPic;
    private String aadharBackPic;
    private String panNumber;
    private String pancardPic;
    private String profilePic;

    private String hosterStatus;
    private String approvalStatus;
}