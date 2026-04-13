package com.kerwyn.xmlvalidator.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.io.InputStream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ValidationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private byte[] loadResource(String name) throws Exception {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(name)) {
            return in.readAllBytes();
        }
    }

    @Test
    void validXmlReturns200WithValidStatus() throws Exception {
        MockMultipartFile xml = new MockMultipartFile("xml", "valid.xml",
                "application/xml", loadResource("valid.xml"));
        MockMultipartFile xsd = new MockMultipartFile("xsd", "schema.xsd",
                "application/xml", loadResource("schema.xsd"));

        mockMvc.perform(multipart("/api/v1/validate").file(xml).file(xsd))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VALID"))
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    void invalidXmlReturns200WithInvalidStatus() throws Exception {
        MockMultipartFile xml = new MockMultipartFile("xml", "invalid.xml",
                "application/xml", loadResource("invalid.xml"));
        MockMultipartFile xsd = new MockMultipartFile("xsd", "schema.xsd",
                "application/xml", loadResource("schema.xsd"));

        mockMvc.perform(multipart("/api/v1/validate").file(xml).file(xsd))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INVALID"))
                .andExpect(jsonPath("$.errors").isNotEmpty());
    }

    @Test
    void missingXmlPartReturns400() throws Exception {
        MockMultipartFile xsd = new MockMultipartFile("xsd", "schema.xsd",
                "application/xml", loadResource("schema.xsd"));

        mockMvc.perform(multipart("/api/v1/validate").file(xsd))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingXsdPartReturns400() throws Exception {
        MockMultipartFile xml = new MockMultipartFile("xml", "valid.xml",
                "application/xml", loadResource("valid.xml"));

        mockMvc.perform(multipart("/api/v1/validate").file(xml))
                .andExpect(status().isBadRequest());
    }
}
