package com.iagenerator.codejava.controller;

import com.iagenerator.codejava.client.dto.LlamaModel;
import com.iagenerator.codejava.dto.ModelResponse;
import com.iagenerator.codejava.service.ModelService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/models")
public class ModelController {

    private final ModelService modelService;

    public ModelController(ModelService modelService) {
        this.modelService = modelService;
    }

    @GetMapping
    public List<ModelResponse> listModels() {
        List<ModelResponse> lista = modelService.listModels().stream().map(elem -> new ModelResponse(elem.id())).toList();
        return lista;
    }
}