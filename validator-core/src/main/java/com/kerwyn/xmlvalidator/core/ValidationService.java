package com.kerwyn.xmlvalidator.core;

import com.kerwyn.xmlvalidator.model.ValidationReport;

import java.io.InputStream;

public interface ValidationService {
    ValidationReport validate(InputStream xml, InputStream xsd, String xmlName, String xsdName);
}
