package com.arasmo.carrentalsales.carrentalsale_service.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arasmo.carrentalsales.carrentalsale_service.dto.HosterDocumentsRequest;
import com.arasmo.carrentalsales.carrentalsale_service.dto.HosterRequest;
import com.arasmo.carrentalsales.carrentalsale_service.dto.HosterResponse;
import com.arasmo.carrentalsales.carrentalsale_service.dto.HosterStatusRequest;
import com.arasmo.carrentalsales.carrentalsale_service.service.HosterService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/hosters")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class HosterController {
    @Autowired
    private HosterService hosterService; 

    // create hoster
    @PostMapping(value = "/register", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public  ResponseEntity<HosterResponse> registerHoster(@ModelAttribute HosterRequest request){

        return ResponseEntity.ok(hosterService.createHoster(request));
    }
            // return hosterService.createHoster(userId,name,alternateMobile,address,
            // stateId,cityId,pincode,aadharNumber,panNumber, aadharFront, aadharBack, panCard, profilePic);
 

    // Get by user Id
     @GetMapping("/user/{userId}")
    public ResponseEntity<HosterResponse> getHosterByUserId(@PathVariable Long userId) {
        HosterResponse response = hosterService.getHosterByUserId(userId);
        return ResponseEntity.ok(response );
    }

    // Get by id - hoster id
    @GetMapping("/{id}")
    public ResponseEntity<HosterResponse> getHosterById(@PathVariable Long id){
        HosterResponse response = hosterService.getHosterById(id);
        return ResponseEntity.ok(response);
    }

    // get All Hosters
    @GetMapping
    public ResponseEntity <List<HosterResponse>> getAllHosters(){
        List<HosterResponse> responses = hosterService.getAllHosters();
        return ResponseEntity.ok(responses);
    }

    // update Hoster
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<HosterResponse> updateHoster(@PathVariable Long id, 
                                                            @ModelAttribute HosterRequest request,
                                                            @ModelAttribute HosterDocumentsRequest docs){
        HosterResponse response = hosterService.updateHoster(id, request, docs);
        return ResponseEntity.ok(response);
    }

    //delete mapping 
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteHoster(@PathVariable Long id){
            hosterService.deleteHoster(id);
        return ResponseEntity.ok("Hoster deleted Successfully");
    }

    // Approval Status
    @PatchMapping("/{id}/status")
    public ResponseEntity<HosterResponse> updateHosterStatus(@PathVariable Long id, 
                                            @RequestBody HosterStatusRequest hosterStatusRequest){
        HosterResponse response  = hosterService.updateHosterStatus(id, hosterStatusRequest);
        return ResponseEntity.ok(response);
    }
}
