
package com.iagenerator.codejava.service;

import com.iagenerator.codejava.client.dto.LlamaResponse;
import com.iagenerator.codejava.client.dto.LlamaUsage;
import tools.jackson.databind.JsonNode;
import com.iagenerator.codejava.client.LlamaClient;
import com.iagenerator.codejava.dto.GenerationRequest;
import com.iagenerator.codejava.dto.GenerationResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

//Service: Executa a lógica do programa
@Service
public class GenerationService {

    //Injeção de dependência para o LlamaClient
    private final LlamaClient llamaClient;
    //Injeção de dependência do tamanho do contexto, contido em application.properties
    private final int contextSize;

    public GenerationService(
            LlamaClient llamaClient,
            //valor pego de application.properties
            @Value("${llama.context-size:8192}") int contextSize
    ) {
        this.llamaClient = llamaClient;
        this.contextSize = contextSize;
    }

    //valida a resposta do Llama.cpp
    private void validateResponse(LlamaResponse response) {

        if (response == null
                || response.choices() == null
                || response.choices().isEmpty()
                || response.choices().get(0).message() == null
                || response.choices().get(0).message().content() == null
                || response.choices().get(0).message().content().isBlank()) {

            throw new IllegalStateException(
                    "O Llama.cpp retornou uma resposta inválida."
            );
        }


    }

    
    public GenerationResponse generate(GenerationRequest request) {

        long startTime = System.nanoTime();

        LlamaResponse response = llamaClient.generate(
                request.prompt(),
                request.prog_language()
        );

        validateResponse(response);

        String generatedCode =
                response.choices().get(0).message().content();

        LlamaUsage usage = response.usage();

        int inputTokens = 0;
        int outputTokens = 0;
        int totalTokens = 0;

        if (usage != null) {
            inputTokens = usage.prompt_tokens();
            outputTokens = usage.completion_tokens();
            totalTokens = usage.total_tokens();
        }
        long endTime = System.nanoTime();
        long generationTimeMs =
                (endTime - startTime) / 1_000_000;

        double tokensPerSecond = generationTimeMs > 0
                ? outputTokens / (generationTimeMs / 1000.0)
                : 0;

        double contextUsagePercent =
                (inputTokens / (double) contextSize) * 100;

        return new GenerationResponse(
                generatedCode,
                request.prog_language(),
                inputTokens,
                outputTokens,
                totalTokens,
                generationTimeMs,
                tokensPerSecond,
                contextUsagePercent
        );
    }
}
