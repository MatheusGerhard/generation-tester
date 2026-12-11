
package com.iagenerator.codejava.service;

import com.iagenerator.codejava.client.LlamaClient;
import com.iagenerator.codejava.client.dto.LlamaModel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelServiceTest {

    @Mock
    private LlamaClient llamaClient;

    private ModelService modelService;

    @BeforeEach
    void setUp() {
        modelService = new ModelService(llamaClient);
    }

    @Test
    void shouldReturnAvailableModels() {
        List<LlamaModel> expectedModels = List.of(
                new LlamaModel("Qwen"),
                new LlamaModel("Llama")
        );

        when(llamaClient.listModels()).thenReturn(expectedModels);

        List<LlamaModel> result = modelService.listModels();

        assertEquals(expectedModels, result);
        verify(llamaClient, times(1)).listModels();
    }

    @Test
    void shouldUseCacheWithoutCallingLlamaClientAgain() {
        List<LlamaModel> expectedModels = List.of(
                new LlamaModel("Qwen"),
                new LlamaModel("Llama")
        );

        when(llamaClient.listModels()).thenReturn(expectedModels);

        List<LlamaModel> firstResult = modelService.listModels();
        List<LlamaModel> secondResult = modelService.listModels();

        assertEquals(firstResult, secondResult);
        verify(llamaClient, times(1)).listModels();
    }

    @Test
    void shouldRefreshCacheAfterExpiration() {
        List<LlamaModel> firstModels = List.of(
                new LlamaModel("Qwen")
        );

        List<LlamaModel> updatedModels = List.of(
                new LlamaModel("Qwen"),
                new LlamaModel("Llama")
        );

        when(llamaClient.listModels())
                .thenReturn(firstModels)
                .thenReturn(updatedModels);

        List<LlamaModel> firstResult = modelService.listModels();

        // Simula um cache com mais de 60 segundos.
        ReflectionTestUtils.setField(
                modelService,
                "cacheTime",
                System.currentTimeMillis() - 60001
        );

        List<LlamaModel> secondResult = modelService.listModels();

        assertEquals(1, firstResult.size());
        assertEquals(2, secondResult.size());

        verify(llamaClient, times(2)).listModels();
    }

    @Test
    void shouldCacheEmptyModelList() {
        when(llamaClient.listModels()).thenReturn(List.of());

        List<LlamaModel> firstResult = modelService.listModels();
        List<LlamaModel> secondResult = modelService.listModels();

        assertTrue(firstResult.isEmpty());
        assertTrue(secondResult.isEmpty());

        verify(llamaClient, times(1)).listModels();
    }

    @Test
    void shouldReturnTrueWhenModelExists() {
        when(llamaClient.listModels()).thenReturn(
                List.of(new LlamaModel("Qwen"))
        );

        assertTrue(modelService.exists("Qwen"));

        verify(llamaClient, times(1)).listModels();
    }

    @Test
    void shouldReturnFalseWhenModelDoesNotExist() {
        when(llamaClient.listModels()).thenReturn(
                List.of(new LlamaModel("Qwen"))
        );

        assertFalse(modelService.exists("Gemma"));

        verify(llamaClient, times(1)).listModels();
    }
}
