
package com.arasmo.carrentalsales.carrentalsale_service.service;

import java.io.IOException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.arasmo.carrentalsales.carrentalsale_service.dto.HosterDocumentsRequest;
import com.arasmo.carrentalsales.carrentalsale_service.dto.HosterRequest;
import com.arasmo.carrentalsales.carrentalsale_service.dto.HosterResponse;
import com.arasmo.carrentalsales.carrentalsale_service.dto.HosterStatusRequest;

@Service
public interface HosterService {
  
// get by id
    // HosterRequest getHosterByUserId(Long userId);

    // method1 - creates a hoster data
    HosterResponse createHoster(HosterRequest request);
   
    //method 2 - calling from hosteruploadcontroller
    void uploadDocuments(Long hosterId, HosterDocumentsRequest docs) throws IOException;
    
    // method 3 - get Hoster data by user Id
    HosterResponse getHosterByUserId(Long userId);

    HosterResponse getHosterById(Long id);

    List<HosterResponse> getAllHosters();

    HosterResponse updateHoster(Long id, HosterRequest request, HosterDocumentsRequest docs);

    void deleteHoster(Long id);

    HosterResponse updateHosterStatus(Long id, HosterStatusRequest hosterStatusRequest);




} 
