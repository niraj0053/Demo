package com.integra.customermgmt.ports.adapter.services.BulkRegistration;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.integra.customermgmt.application.KYC.Person.BulkPersonRegistrationService;

import java.util.Map;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("customermgmt/person")
@RequiredArgsConstructor
public class BulkPersonRegistrationServices {
     private final BulkPersonRegistrationService bulkPersonRegistrationAppService;

   @PostMapping(value = "/bulk-register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   public ResponseEntity<?> bulkRegister(@RequestParam("file") MultipartFile file) {
    
       Map<String, Object> response = bulkPersonRegistrationAppService.processCsv(file);
       return ResponseEntity.ok(response);
   }
}
