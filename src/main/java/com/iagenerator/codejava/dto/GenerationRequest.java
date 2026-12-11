package com.iagenerator.codejava.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenerationRequest(

        @NotBlank(message = "O prompt é obrigatório.")
        @Size(max = 10000, message = "O prompt deve ter no máximo 10.000 caracteres.")
        String prompt,

        @NotBlank(message = "A linguagem é obrigatória.")
        String prog_language,

        @NotBlank(message = "Você deve informar o modelo utilizado.")
        String model
) {}