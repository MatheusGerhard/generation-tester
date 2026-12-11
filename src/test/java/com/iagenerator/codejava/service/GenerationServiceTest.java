
package com.iagenerator.codejava.service;

import com.iagenerator.codejava.client.LlamaClient;
import com.iagenerator.codejava.client.dto.LlamaChoice;
import com.iagenerator.codejava.client.dto.LlamaMessage;
import com.iagenerator.codejava.client.dto.LlamaResponse;
import com.iagenerator.codejava.client.dto.LlamaUsage;
import com.iagenerator.codejava.dto.GenerationRequest;
import com.iagenerator.codejava.dto.GenerationResponse;
import com.iagenerator.codejava.exception.ModelNotFoundException;
import com.iagenerator.codejava.service.ModelService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GenerationServiceTest {

    @Mock
    private LlamaClient llamaClient;
    @Mock
    private ModelService modelService;

    private GenerationService generationService;

    @BeforeEach
    void setUp() {
        generationService = new GenerationService(
                llamaClient,
                8192,
                modelService
        );
    }

    @Test
    void shouldGenerateCodeSuccessfully() {
        when(modelService.exists("Qwen"))
                .thenReturn(true);
        // Arrange: prepara os dados do teste
        GenerationRequest request = new GenerationRequest(
                "Crie uma classe Pessoa",
                "Java",
                "Qwen"
        );

        LlamaResponse llamaResponse = new LlamaResponse(
                List.of(
                        new LlamaChoice(
                                new LlamaMessage(
                                        "assistant",
                                        "public class Pessoa {}"
                                ),
                                "stop"
                        )
                ),
                new LlamaUsage(10, 20, 30)
        );

        when(llamaClient.generate(
                request.prompt(),
                request.prog_language(),
                request.model()
        )).thenReturn(llamaResponse);

        // Act: executa o método que queremos testar
        GenerationResponse response =
                generationService.generate(request);

        // Assert: verifica os resultados
        assertEquals(
                "public class Pessoa {}",
                response.generatedCode()
        );

        assertEquals("Java", response.language());

        assertEquals(10, response.input_tokens());
        assertEquals(20, response.output_tokens());
        assertEquals(30, response.total_tokens());

        assertTrue(response.generationTimeMs() >= 0);
        assertTrue(response.tokensPerSecond() >= 0);

        verify(llamaClient).generate(
                request.prompt(),
                request.prog_language(),
                request.model()
        );
    }

    @Test
    void shouldHandleMissingUsage() {
        when(modelService.exists("Qwen"))
                .thenReturn(true);
        GenerationRequest request = new GenerationRequest(
                "Crie uma classe Pessoa",
                "Java",
                "Qwen"
        );

        LlamaResponse llamaResponse = new LlamaResponse(
                List.of(
                        new LlamaChoice(
                                new LlamaMessage(
                                        "assistant",
                                        "public class Pessoa {}"
                                ),
                                "stop"
                        )
                ),
                null
        );

        when(llamaClient.generate(
                request.prompt(),
                request.prog_language(),
                request.model()
        )).thenReturn(llamaResponse);

        GenerationResponse response =
                generationService.generate(request);

        assertEquals(0, response.input_tokens());
        assertEquals(0, response.output_tokens());
        assertEquals(0, response.total_tokens());
    }

    @Test
    void shouldRejectInvalidResponse() {
        when(modelService.exists("Qwen"))
                .thenReturn(true);
        GenerationRequest request = new GenerationRequest(
                "Crie uma classe Pessoa",
                "Java",
                "Qwen"
        );

        LlamaResponse llamaResponse = new LlamaResponse(
                List.of(),
                new LlamaUsage(10, 20, 30)
        );

        when(llamaClient.generate(
                request.prompt(),
                request.prog_language(),
                request.model()
        )).thenReturn(llamaResponse);

        assertThrows(
                IllegalStateException.class,
                () -> generationService.generate(request)
        );
    }
    @Test
    void shouldRejectUnavailableModel() {

        when(modelService.exists("modelo-inexistente"))
                .thenReturn(false);
        GenerationRequest request = new GenerationRequest(
                "Faça uma classe de livro",
                "Java",
                "modelo-inexistente"
        );

        assertThrows(
                ModelNotFoundException.class,
                () -> generationService.generate(request)
        );

        verify(llamaClient, never()).generate(request.prompt(), request.prog_language(), request.model());
    }
}
