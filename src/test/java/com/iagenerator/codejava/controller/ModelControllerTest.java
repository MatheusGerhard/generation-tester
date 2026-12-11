
package com.iagenerator.codejava.controller;

import com.iagenerator.codejava.client.dto.LlamaModel;
import com.iagenerator.codejava.service.ModelService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ModelController.class)
class ModelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ModelService modelService;

    @Test
    void shouldReturnAvailableModels() throws Exception {

        when(modelService.listModels()).thenReturn(
                List.of(
                        new LlamaModel("Qwen"),
                        new LlamaModel("Llama")
                )
        );

        mockMvc.perform(get("/api/models"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].modelId").value("Qwen"))
                .andExpect(jsonPath("$[1].modelId").value("Llama"))
                .andExpect(jsonPath("$.length()").value(2));
    }
}
