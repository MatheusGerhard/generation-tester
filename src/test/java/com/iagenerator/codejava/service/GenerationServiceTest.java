
package com.iagenerator.codejava.service;

import com.iagenerator.codejava.client.LlamaClient;
import com.iagenerator.codejava.client.dto.LlamaChoice;
import com.iagenerator.codejava.client.dto.LlamaMessage;
import com.iagenerator.codejava.client.dto.LlamaResponse;
import com.iagenerator.codejava.client.dto.LlamaUsage;
import com.iagenerator.codejava.dto.GenerationRequest;
import com.iagenerator.codejava.dto.GenerationResponse;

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

    private GenerationService generationService;

    @BeforeEach
    void setUp() {
        generationService = new GenerationService(
                llamaClient,
                8192
        );
    }

    @Test
    void shouldGenerateCodeSuccessfully() {

        // Arrange: prepara os dados do teste
        GenerationRequest request = new GenerationRequest(
                "Crie uma classe Pessoa",
                "Java"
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
                request.prog_language()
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
                request.prog_language()
        );
    }

    @Test
    void shouldHandleMissingUsage() {

        GenerationRequest request = new GenerationRequest(
                "Crie uma classe Pessoa",
                "Java"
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
                request.prog_language()
        )).thenReturn(llamaResponse);

        GenerationResponse response =
                generationService.generate(request);

        assertEquals(0, response.input_tokens());
        assertEquals(0, response.output_tokens());
        assertEquals(0, response.total_tokens());
    }

    @Test
    void shouldRejectInvalidResponse() {

        GenerationRequest request = new GenerationRequest(
                "Crie uma classe Pessoa",
                "Java"
        );

        LlamaResponse llamaResponse = new LlamaResponse(
                List.of(),
                new LlamaUsage(10, 20, 30)
        );

        when(llamaClient.generate(
                request.prompt(),
                request.prog_language()
        )).thenReturn(llamaResponse);

        assertThrows(
                IllegalStateException.class,
                () -> generationService.generate(request)
        );
    }
}
