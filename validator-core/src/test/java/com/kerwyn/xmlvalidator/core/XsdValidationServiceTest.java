package com.kerwyn.xmlvalidator.core;

import com.kerwyn.xmlvalidator.model.ValidationReport;
import com.kerwyn.xmlvalidator.model.ValidationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class XsdValidationServiceTest {

    private XsdValidationService service;

    @BeforeEach
    void setUp() {
        service = new XsdValidationService();
    }

    @Test
    void validXmlReturnsValid() {
        InputStream xml = getClass().getClassLoader().getResourceAsStream("valid.xml");
        InputStream xsd = getClass().getClassLoader().getResourceAsStream("schema.xsd");

        ValidationReport report = service.validate(xml, xsd, "valid.xml", "schema.xsd");

        assertEquals(ValidationStatus.VALID, report.getStatus());
        assertTrue(report.getErrors().isEmpty());
        assertEquals("valid.xml", report.getXmlName());
        assertEquals("schema.xsd", report.getXsdName());
        assertNotNull(report.getStartedAt());
        assertNotNull(report.getFinishedAt());
        assertNull(report.getSystemMessage());
    }

    @Test
    void invalidXmlReturnsInvalid() {
        InputStream xml = getClass().getClassLoader().getResourceAsStream("invalid.xml");
        InputStream xsd = getClass().getClassLoader().getResourceAsStream("schema.xsd");

        ValidationReport report = service.validate(xml, xsd, "invalid.xml", "schema.xsd");

        assertEquals(ValidationStatus.INVALID, report.getStatus());
        assertFalse(report.getErrors().isEmpty());
        // Each error should have severity, line, and message
        report.getErrors().forEach(e -> {
            assertNotNull(e.getSeverity());
            assertNotNull(e.getMessage());
        });
    }

    @Test
    void malformedXmlReturnsSystemErrorOrInvalid() {
        // Malformed XML (not well-formed) — may produce collected errors or system error
        String malformed = "<<<not xml at all>>>";
        InputStream xml = new ByteArrayInputStream(malformed.getBytes(StandardCharsets.UTF_8));
        InputStream xsd = getClass().getClassLoader().getResourceAsStream("schema.xsd");

        ValidationReport report = service.validate(xml, xsd, "malformed.xml", "schema.xsd");

        // Either SYSTEM_ERROR (no collected errors) or INVALID (parser collected errors before dying)
        assertTrue(
            report.getStatus() == ValidationStatus.SYSTEM_ERROR ||
            report.getStatus() == ValidationStatus.INVALID
        );
    }

    @Test
    void timestampsArePopulated() {
        InputStream xml = getClass().getClassLoader().getResourceAsStream("valid.xml");
        InputStream xsd = getClass().getClassLoader().getResourceAsStream("schema.xsd");

        ValidationReport report = service.validate(xml, xsd, "valid.xml", "schema.xsd");

        assertNotNull(report.getStartedAt());
        assertNotNull(report.getFinishedAt());
        assertFalse(report.getFinishedAt().isBefore(report.getStartedAt()));
    }
}
