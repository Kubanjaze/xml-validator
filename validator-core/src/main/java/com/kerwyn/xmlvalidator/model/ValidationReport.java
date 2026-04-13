package com.kerwyn.xmlvalidator.model;

import java.time.Instant;
import java.util.List;

public class ValidationReport {

    private String xmlName;
    private String xsdName;
    private ValidationStatus status;
    private Instant startedAt;
    private Instant finishedAt;
    private List<ValidationError> errors;
    private String systemMessage;

    public ValidationReport() {}

    public String getXmlName() { return xmlName; }
    public void setXmlName(String xmlName) { this.xmlName = xmlName; }

    public String getXsdName() { return xsdName; }
    public void setXsdName(String xsdName) { this.xsdName = xsdName; }

    public ValidationStatus getStatus() { return status; }
    public void setStatus(ValidationStatus status) { this.status = status; }

    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }

    public Instant getFinishedAt() { return finishedAt; }
    public void setFinishedAt(Instant finishedAt) { this.finishedAt = finishedAt; }

    public List<ValidationError> getErrors() { return errors; }
    public void setErrors(List<ValidationError> errors) { this.errors = errors; }

    public String getSystemMessage() { return systemMessage; }
    public void setSystemMessage(String systemMessage) { this.systemMessage = systemMessage; }
}
