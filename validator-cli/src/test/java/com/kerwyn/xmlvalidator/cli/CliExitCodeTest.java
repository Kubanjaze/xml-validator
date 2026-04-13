package com.kerwyn.xmlvalidator.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CliExitCodeTest {

    @TempDir
    Path tempDir;

    private Path copyResource(String resourceName) throws Exception {
        Path dest = tempDir.resolve(resourceName);
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(resourceName)) {
            assertNotNull(in, "Test resource not found: " + resourceName);
            Files.copy(in, dest);
        }
        return dest;
    }

    @Test
    void validXmlExitsZero() throws Exception {
        Path xml = copyResource("valid.xml");
        Path xsd = copyResource("schema.xsd");
        Path out = tempDir.resolve("report.json");

        int exitCode = new CommandLine(new XmlValidatorApp()).execute(
                "validate", "--xml", xml.toString(), "--xsd", xsd.toString(), "--out", out.toString());

        assertEquals(ExitCodes.VALID, exitCode);
        assertTrue(Files.exists(out));
        String json = Files.readString(out);
        assertTrue(json.contains("\"VALID\""));
    }

    @Test
    void invalidXmlExitsTwo() throws Exception {
        Path xml = copyResource("invalid.xml");
        Path xsd = copyResource("schema.xsd");
        Path out = tempDir.resolve("report.json");

        int exitCode = new CommandLine(new XmlValidatorApp()).execute(
                "validate", "--xml", xml.toString(), "--xsd", xsd.toString(), "--out", out.toString());

        assertEquals(ExitCodes.INVALID, exitCode);
        assertTrue(Files.exists(out));
        String json = Files.readString(out);
        assertTrue(json.contains("\"INVALID\""));
    }

    @Test
    void missingXmlFileExitsOne() {
        Path out = tempDir.resolve("report.json");

        int exitCode = new CommandLine(new XmlValidatorApp()).execute(
                "validate", "--xml", "/nonexistent.xml", "--xsd", "/nonexistent.xsd", "--out", out.toString());

        assertEquals(ExitCodes.SYSTEM_ERROR, exitCode);
    }
}
