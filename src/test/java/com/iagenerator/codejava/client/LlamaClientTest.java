
package com.iagenerator.codejava.client;

import com.iagenerator.codejava.client.dto.LlamaResponse;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.test.web.client.MockRestServiceServer;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class LlamaClientTest {

    @Test
    void shouldSendRequestAndReceiveResponse() {

        // Arrange: configura um servidor HTTP simulado
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("http://localhost:8081");

        MockRestServiceServer server =
                MockRestServiceServer.bindTo(builder).build();

        RestClient restClient = builder.build();

        LlamaClient llamaClient = new LlamaClient(
                restClient,
                "local-model"
        );

        String jsonResponse = """
                {
                    "choices": [
                        {
                            "message": {
                                "role": "assistant",
                                "content": "public class Pessoa {}"
                            },
                            "finish_reason": "stop"
                        }
                    ],
                    "usage": {
                        "prompt_tokens": 10,
                        "completion_tokens": 20,
                        "total_tokens": 30
                    }
                }
                """;

        server.expect(requestTo(
                        "http://localhost:8081/v1/chat/completions"
                ))
                .andExpect(method(org.springframework.http.HttpMethod.POST))
                .andRespond(withSuccess(
                        jsonResponse,
                        MediaType.APPLICATION_JSON
                ));

        // Act: chama o cliente
        LlamaResponse response = llamaClient.generate(
                "Crie uma classe Pessoa",
                "Java"
        );

        // Assert: verifica a resposta recebida
        assertNotNull(response);
        assertEquals(
                "public class Pessoa {}",
                response.choices().get(0).message().content()
        );

        assertEquals(10, response.usage().prompt_tokens());
        assertEquals(20, response.usage().completion_tokens());
        assertEquals(30, response.usage().total_tokens());

        server.verify();
    }
}
