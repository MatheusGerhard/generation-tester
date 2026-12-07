
package com.iagenerator.codejava.client.dto;

public record LlamaUsage(
        int prompt_tokens,
        int completion_tokens,
        int total_tokens
) {
}
