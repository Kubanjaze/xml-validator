package com.kerwyn.xmlvalidator.core;

import com.kerwyn.xmlvalidator.model.ValidationError;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXParseException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CollectingErrorHandler implements ErrorHandler {

    private final List<ValidationError> errors = new ArrayList<>();

    @Override
    public void warning(SAXParseException e) {
        errors.add(toValidationError("WARNING", e));
    }

    @Override
    public void error(SAXParseException e) {
        errors.add(toValidationError("ERROR", e));
    }

    @Override
    public void fatalError(SAXParseException e) {
        errors.add(toValidationError("FATAL", e));
    }

    public List<ValidationError> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    private static ValidationError toValidationError(String severity, SAXParseException e) {
        int line = e.getLineNumber() > 0 ? e.getLineNumber() : -1;
        int column = e.getColumnNumber() > 0 ? e.getColumnNumber() : -1;
        return new ValidationError(severity, line, column, e.getMessage());
    }
}
