package com.iagenerator.codejava.dto;

public record GenerationResponse(String generatedCode,
                                 String language,
                                 int input_tokens,
                                 int output_tokens,
                                 int total_tokens,
                                 long generationTimeMs,
                                 double tokensPerSecond,
                                 double contextUsagePercent) {
}
