package com.iagenerator.codejava.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LlamaModelsResponse(
        List<LlamaModel> data
) {}