package com.arasmo.carrentalsales.carrentalsale_service.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class HosterRequest {

    // private Long id;         //here id of hoster should come from Db when saved, before yuo cant get
    private Long userId;
    private String name;
    private String alternateMobile;
    private String address;
    private Long stateId;
    private Long cityId;
    private String pincode;
    private String aadharNumber;
    private String panNumber;

    // private String hosterStatus;
    // private String approvalStatus;
}
