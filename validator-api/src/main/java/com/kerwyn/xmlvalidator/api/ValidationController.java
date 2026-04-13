package com.kerwyn.xmlvalidator.api;

import com.kerwyn.xmlvalidator.core.ValidationService;
import com.kerwyn.xmlvalidator.model.ValidationReport;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1")
public class ValidationController {

    private final ValidationService validationService;

    public ValidationController(ValidationService validationService) {
        this.validationService = validationService;
    }

    @PostMapping("/validate")
    public ResponseEntity<ValidationReport> validate(
            @RequestParam("xml") MultipartFile xmlFile,
            @RequestParam("xsd") MultipartFile xsdFile) {
        try {
            ValidationReport report = validationService.validate(
                    xmlFile.getInputStream(),
                    xsdFile.getInputStream(),
                    xmlFile.getOriginalFilename(),
                    xsdFile.getOriginalFilename());
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
