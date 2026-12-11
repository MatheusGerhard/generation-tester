
package com.iagenerator.codejava.controller;

import com.iagenerator.codejava.dto.GenerationResponse;
import com.iagenerator.codejava.service.GenerationService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GenerationController.class)
class GenerationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GenerationService generationService;

    @Test
    void shouldReceiveRequestAndReturnGeneratedCode() throws Exception {
        // Arrange
        GenerationResponse response = new GenerationResponse(
                "public class Pessoa {}",
                "Java",
                10,
                20,
                30,
                1500,
                13.33,
                0.12
        );

        when(generationService.generate(any()))
                .thenReturn(response);

        String requestJson = """
                {
                    "prompt": "Crie uma classe Pessoa",
                    "prog_language": "Java",
                    "model": "Qwen"
                }
                """;

        // Act e Assert
        mockMvc.perform(post("/api/generation")
                        .contentType(APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.generatedCode")
                        .value("public class Pessoa {}"))
                .andExpect(jsonPath("$.language")
                        .value("Java"))
                .andExpect(jsonPath("$.input_tokens")
                        .value(10));

        verify(generationService).generate(any());
    }

    @Test
    void shouldRejectRequestWithBlankPrompt() throws Exception {

        // Arrange
        String requestJson = """
                {
                    "prompt": "",
                    "prog_language": "Java",
                    "model": "Qwen"
                }
                """;

        // Act e Assert
        mockMvc.perform(post("/api/generation")
                        .contentType(APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        verifyNoInteractions(generationService);
    }
}
