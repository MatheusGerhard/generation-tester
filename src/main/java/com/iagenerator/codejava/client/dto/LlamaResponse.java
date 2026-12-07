
package com.iagenerator.codejava.client.dto;

import java.util.List;

public record LlamaResponse(
        List<LlamaChoice> choices,
        LlamaUsage usage
) {
}
