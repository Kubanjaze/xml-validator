package com.kerwyn.xmlvalidator.core;

import com.kerwyn.xmlvalidator.model.ValidationError;
import com.kerwyn.xmlvalidator.model.ValidationReport;
import com.kerwyn.xmlvalidator.model.ValidationStatus;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.InputStream;
import java.time.Instant;
import java.util.List;

public class XsdValidationService implements ValidationService {

    @Override
    public ValidationReport validate(InputStream xml, InputStream xsd, String xmlName, String xsdName) {
        ValidationReport report = new ValidationReport();
        report.setXmlName(xmlName);
        report.setXsdName(xsdName);
        report.setStartedAt(Instant.now());

        CollectingErrorHandler errorHandler = new CollectingErrorHandler();

        try {
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = factory.newSchema(new StreamSource(xsd));
            Validator validator = schema.newValidator();
            validator.setErrorHandler(errorHandler);
            validator.validate(new StreamSource(xml));
        } catch (Exception e) {
            // Schema validation often both calls the error handler AND throws.
            // If errors were collected, this is INVALID (not SYSTEM_ERROR).
            if (errorHandler.getErrors().isEmpty()) {
                report.setStatus(ValidationStatus.SYSTEM_ERROR);
                report.setSystemMessage(e.getMessage());
                report.setErrors(List.of());
                report.setFinishedAt(Instant.now());
                return report;
            }
        }

        List<ValidationError> errors = errorHandler.getErrors();
        report.setErrors(errors);
        report.setStatus(errors.isEmpty() ? ValidationStatus.VALID : ValidationStatus.INVALID);
        report.setFinishedAt(Instant.now());
        return report;
    }
}
