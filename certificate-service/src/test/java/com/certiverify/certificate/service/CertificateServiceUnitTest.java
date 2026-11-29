package com.certiverify.certificate.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.certiverify.certificate.entity.Certificate;
import com.certiverify.certificate.repository.CertificateRepository;

class CertificateServiceUnitTest {

    private final CertificateRepository repository = mock(CertificateRepository.class);
    private final CertificateService service = new CertificateService(repository);

    @Test
    void generateCreatesValidCertificateWithSha256Hash() throws Exception {
        when(repository.existsByCertificateId(anyString())).thenReturn(false);
        when(repository.save(any(Certificate.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Certificate result = service.generate(" Ravi ", " ABC University ", " B.Tech ");

        String expectedData = "RaviABC UniversityB.Tech" + LocalDate.now();
        byte[] bytes = MessageDigest.getInstance("SHA-256")
                .digest(expectedData.getBytes(StandardCharsets.UTF_8));
        StringBuilder expectedHash = new StringBuilder();
        for (byte value : bytes) expectedHash.append(String.format("%02x", value));

        assertTrue(result.getCertificateId().startsWith("CERT-"));
        assertEquals("Ravi", result.getHolderName());
        assertEquals("ABC University", result.getInstitutionName());
        assertEquals("B.Tech", result.getCourseName());
        assertEquals("VALID", result.getStatus());
        assertEquals(expectedHash.toString(), result.getCertificateHash());
        verify(repository).save(result);
    }

    @Test
    void findByCertificateIdReturnsStoredCertificate() {
        Certificate certificate = new Certificate();
        certificate.setCertificateId("CERT-123");
        when(repository.findByCertificateId("CERT-123")).thenReturn(Optional.of(certificate));

        assertSame(certificate, service.findByCertificateId("CERT-123"));
    }

    @Test
    void findByCertificateIdThrowsWhenMissing() {
        when(repository.findByCertificateId("MISSING")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.findByCertificateId("MISSING"));
    }
}
