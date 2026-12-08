
package com.iagenerator.codejava.client;
import com.iagenerator.codejava.client.dto.LlamaResponse;
import com.iagenerator.codejava.exception.LlamaUnavailableException;
import org.springframework.web.client.RestClientException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

import com.iagenerator.codejava.client.dto.LlamaModel;
import com.iagenerator.codejava.client.dto.LlamaModelsResponse;



@Component
public class LlamaClient {

    //Injeção de dependência de RestClient
    private final RestClient restClient;
    private final String model;

    public LlamaClient(
            //Injeção de dependência
            RestClient llamaRestClient,
            //Valor pego do application.properties
            @Value("${llama.model}") String model
    ) {
        this.restClient = llamaRestClient;
        this.model = model;
    }

    //Monta a requisição seguindo os padrões da API do Llama.cpp
    public LlamaResponse generate(String prompt, String language) {

        String systemPrompt = """
                Você é um assistente especializado em programação.
                Gere códigos corretos, organizados e bem formatados.
                Utilize a linguagem de programação solicitada.
                """;

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of(
                                "role", "system",
                                "content", systemPrompt
                        ),
                        Map.of(
                                "role", "user",
                                "content", "Linguagem: " + language
                                        + "\nSolicitação: " + prompt
                        )
                ),
                "temperature", 0.2,
                "max_tokens", 2048,
                "stream", false
        );

        try {
            //Faz uma requisição POST para o restClient, configurado com o LlamaConfig
            //para apontar para a URL do Llama.cpp
            return restClient.post()
                    .uri("/v1/chat/completions")
                    .body(requestBody)
                    .retrieve()
                    .body(LlamaResponse.class);

        } catch (RestClientException exception) {
            throw new LlamaUnavailableException(
                    "Não foi possível obter uma resposta do Llama.cpp.",
                    exception
            );
        }
    }

    //Faz um GET para <url-llama>/v1/models que lista os modelos disponíveis e seus metadados
    //Os metadados não estou usando por enquanto
    //Só utilizo o id para identificar o modelo
    public List<LlamaModel> listModels() {
        try {
            LlamaModelsResponse response = restClient
                    .get()
                    .uri("/v1/models")
                    .retrieve()
                    .body(LlamaModelsResponse.class);

            if (response == null || response.data() == null) {
                return List.of();
            }

            return response.data();

        } catch (RestClientException e) {
            throw new LlamaUnavailableException(
                    "Não foi possível consultar os modelos disponíveis.",
                    e
            );
        }
    }
}
