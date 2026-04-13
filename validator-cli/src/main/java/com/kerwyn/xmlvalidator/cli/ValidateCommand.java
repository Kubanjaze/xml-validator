package com.kerwyn.xmlvalidator.cli;

import com.kerwyn.xmlvalidator.core.XsdValidationService;
import com.kerwyn.xmlvalidator.model.ValidationReport;
import com.kerwyn.xmlvalidator.model.ValidationStatus;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.concurrent.Callable;

@Command(name = "validate", description = "Validate an XML file against an XSD schema")
public class ValidateCommand implements Callable<Integer> {

    @Option(names = "--xml", required = true, description = "Path to the XML file")
    private Path xmlPath;

    @Option(names = "--xsd", required = true, description = "Path to the XSD schema file")
    private Path xsdPath;

    @Option(names = "--out", required = true, description = "Path for the JSON report output")
    private Path outPath;

    @Override
    public Integer call() {
        try {
            if (!xmlPath.toFile().exists()) {
                System.err.println("XML file not found: " + xmlPath);
                return ExitCodes.SYSTEM_ERROR;
            }
            if (!xsdPath.toFile().exists()) {
                System.err.println("XSD file not found: " + xsdPath);
                return ExitCodes.SYSTEM_ERROR;
            }

            XsdValidationService service = new XsdValidationService();
            ValidationReport report;

            try (InputStream xmlIn = new FileInputStream(xmlPath.toFile());
                 InputStream xsdIn = new FileInputStream(xsdPath.toFile())) {
                report = service.validate(xmlIn, xsdIn,
                        xmlPath.getFileName().toString(),
                        xsdPath.getFileName().toString());
            }

            ReportWriter.write(report, outPath);
            System.out.println("Report written to: " + outPath);

            return toExitCode(report.getStatus());

        } catch (Exception e) {
            System.err.println("System error: " + e.getMessage());
            return ExitCodes.SYSTEM_ERROR;
        }
    }

    private static int toExitCode(ValidationStatus status) {
        return switch (status) {
            case VALID -> ExitCodes.VALID;
            case INVALID -> ExitCodes.INVALID;
            case SYSTEM_ERROR -> ExitCodes.SYSTEM_ERROR;
        };
    }
}
