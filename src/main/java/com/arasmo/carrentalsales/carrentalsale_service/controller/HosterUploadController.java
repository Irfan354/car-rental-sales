package com.arasmo.carrentalsales.carrentalsale_service.controller;


import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arasmo.carrentalsales.carrentalsale_service.dto.HosterDocumentsRequest;
import com.arasmo.carrentalsales.carrentalsale_service.service.HosterService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/hosters/upload")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class HosterUploadController {

    @Autowired
    private final HosterService hosterService;

  @PostMapping("/{userId}")
    public ResponseEntity<String> uploadHosterDocs( @PathVariable Long userId,
                                                @ModelAttribute HosterDocumentsRequest docs) {

        try {
            hosterService.uploadDocuments(userId, docs);
            return ResponseEntity.ok("Documents uploaded successfully!");
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to upload documents: " + e.getMessage());
        }
    }  
    

} 
