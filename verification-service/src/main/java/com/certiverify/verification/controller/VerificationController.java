package com.certiverify.verification.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.certiverify.verification.client.CertificateServiceClient;
import com.certiverify.verification.dto.CertificateResponse;

import feign.FeignException;
import feign.RetryableException;

@RestController
@RequestMapping("/api/verify")
public class VerificationController {

    private final CertificateServiceClient certificateServiceClient;

    public VerificationController(
            CertificateServiceClient certificateServiceClient) {

        this.certificateServiceClient =
                certificateServiceClient;
    }

    @GetMapping("/{certificateId}")
    public ResponseEntity<?> verify(
            @PathVariable("certificateId")
            String certificateId) {

        CertificateResponse certificate =
                certificateServiceClient
                        .getCertificate(certificateId);

        String calculatedHash =
                generateHash(
                    certificate.getHolderName(),
                    certificate.getInstitutionName(),
                    certificate.getCourseName(),
                    certificate.getIssueDate()
                );

        boolean hashMatches =
                calculatedHash.equalsIgnoreCase(
                        certificate.getCertificateHash()
                );

        boolean statusIsValid =
                "VALID".equalsIgnoreCase(
                        certificate.getStatus()
                );

        boolean verified =
                hashMatches && statusIsValid;

        VerificationResponse response =
                new VerificationResponse(
                    certificate.getCertificateId(),
                    certificate.getHolderName(),
                    certificate.getInstitutionName(),
                    certificate.getCourseName(),
                    certificate.getIssueDate(),
                    certificate.getCertificateHash(),
                    certificate.getStatus(),
                    calculatedHash,
                    hashMatches,
                    statusIsValid,
                    verified
                );

        return ResponseEntity.ok(response);
    }

    /*
     * Each kind of failure now gets its own status code instead of
     * reporting everything as "404 not found".
     */

    // Certificate Service answered "404" -> the certificate really does not exist
    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            FeignException.NotFound e) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(
                    "Certificate is invalid or not found"));
    }

    // Certificate Service is down / timed out (no HTTP response at all)
    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<ErrorResponse> handleUnavailable(
            RetryableException e) {

        return unavailable();
    }

    // Certificate Service answered with some other error
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ErrorResponse> handleDownstream(
            FeignException e) {

        // 503 also covers "no instance registered in Eureka" (load balancer)
        if (e.status() == 503 || e.status() == -1) {
            return unavailable();
        }

        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(new ErrorResponse(
                    "Certificate service returned an error (HTTP "
                    + e.status() + ")"));
    }

    private ResponseEntity<ErrorResponse> unavailable() {

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorResponse(
                    "Certificate service is unavailable. Please try again later."));
    }

    private String generateHash(
            String holderName,
            String institutionName,
            String courseName,
            String issueDate) {

        try {

            String data =
                    holderName.trim()
                    + institutionName.trim()
                    + courseName.trim()
                    + issueDate;

            MessageDigest digest =
                    MessageDigest.getInstance(
                            "SHA-256");

            byte[] hash =
                    digest.digest(
                        data.getBytes(
                            StandardCharsets.UTF_8
                        )
                    );

            StringBuilder result =
                    new StringBuilder();

            for (byte b : hash) {

                result.append(
                    String.format(
                        "%02x",
                        b
                    )
                );
            }

            return result.toString();

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Unable to calculate certificate hash",
                    e
            );
        }
    }

    public static class VerificationResponse {

        private String certificateId;
        private String holderName;
        private String institutionName;
        private String courseName;
        private String issueDate;
        private String storedHash;
        private String calculatedHash;
        private String status;
        private boolean hashMatches;
        private boolean statusIsValid;
        private boolean verified;

        public VerificationResponse(
                String certificateId,
                String holderName,
                String institutionName,
                String courseName,
                String issueDate,
                String storedHash,
                String status,
                String calculatedHash,
                boolean hashMatches,
                boolean statusIsValid,
                boolean verified) {

            this.certificateId = certificateId;
            this.holderName = holderName;
            this.institutionName = institutionName;
            this.courseName = courseName;
            this.issueDate = issueDate;
            this.storedHash = storedHash;
            this.status = status;
            this.calculatedHash = calculatedHash;
            this.hashMatches = hashMatches;
            this.statusIsValid = statusIsValid;
            this.verified = verified;
        }

        public String getCertificateId() {
            return certificateId;
        }

        public String getHolderName() {
            return holderName;
        }

        public String getInstitutionName() {
            return institutionName;
        }

        public String getCourseName() {
            return courseName;
        }

        public String getIssueDate() {
            return issueDate;
        }

        public String getStoredHash() {
            return storedHash;
        }

        public String getCalculatedHash() {
            return calculatedHash;
        }

        public String getStatus() {
            return status;
        }

        public boolean isHashMatches() {
            return hashMatches;
        }

        public boolean isStatusIsValid() {
            return statusIsValid;
        }

        public boolean isVerified() {
            return verified;
        }
    }

    public static class ErrorResponse {

        private String message;

        public ErrorResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }
}