package com.certiverify.certificate.controller;

import java.net.URI;
import java.util.List;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.certiverify.certificate.dto.CertificateUpdateRequest;
import com.certiverify.certificate.entity.Certificate;
import com.certiverify.certificate.service.CertificateService;

@RestController
@RequestMapping("/api/certificates")
public class CertificateController {

    private final CertificateService service;

    public CertificateController(
            CertificateService service) {

        this.service = service;
    }

    /** 201 Created + Location header. */
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<Certificate> generate(
            @RequestParam("holderName")
            String holderName,

            @RequestParam("institutionName")
            String institutionName,

            @RequestParam("courseName")
            String courseName) {

        requireText("holderName", holderName);
        requireText("institutionName", institutionName);
        requireText("courseName", courseName);

        Certificate certificate =
                service.generate(
                    holderName,
                    institutionName,
                    courseName
                );

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .replaceQuery(null)
                .path("/{certificateId}")
                .buildAndExpand(certificate.getCertificateId())
                .toUri();

        return ResponseEntity.created(location).body(certificate);
    }

    /** Public: used for verification. */
    @GetMapping("/{certificateId}")
    public ResponseEntity<Certificate> getCertificate(
            @PathVariable("certificateId")
            String certificateId) {

        Certificate certificate =
                service.findByCertificateId(
                    certificateId);

        return ResponseEntity.ok(certificate);
    }

    /** Authenticated list. Optional filters: ?status=VALID&institutionName=abc */
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public ResponseEntity<List<Certificate>> getAll(
            @RequestParam(name = "status", required = false)
            String status,

            @RequestParam(name = "institutionName", required = false)
            String institutionName) {

        return ResponseEntity.ok(
                service.search(status, institutionName));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{certificateId}")
    public ResponseEntity<Certificate> update(
            @PathVariable("certificateId")
            String certificateId,

            @Valid
            @RequestBody
            CertificateUpdateRequest request) {

        return ResponseEntity.ok(
                service.update(certificateId, request));
    }

    /** ADMIN only (enforced in SecurityConfig). */
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{certificateId}")
    public ResponseEntity<Void> delete(
            @PathVariable("certificateId")
            String certificateId) {

        service.delete(certificateId);

        return ResponseEntity.noContent().build();
    }

    private void requireText(String field, String value) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    field + " must not be blank");
        }
    }
}
