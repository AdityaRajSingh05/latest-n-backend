package org.genc.datavista.governanceservice.controller;

import org.genc.datavista.governanceservice.dto.ComplianceReportRequest;
import org.genc.datavista.governanceservice.service.ComplianceService;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Hidden
@RestController
@RequestMapping("/api/v1/compliance")
public class ComplianceController {

    @Autowired
    private ComplianceService complianceService;

    @PostMapping("/reports")
    public ResponseEntity<Void> receiveReport(@RequestBody ComplianceReportRequest request) {
        System.out.println("Received compliance data for: " + request.getDatasetName());
        complianceService.saveComplianceReport(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
