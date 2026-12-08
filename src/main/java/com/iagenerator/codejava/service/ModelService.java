package com.iagenerator.codejava.service;

import com.iagenerator.codejava.client.LlamaClient;
import com.iagenerator.codejava.client.dto.LlamaModel;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ModelService {

    private final LlamaClient llamaClient;

    public ModelService(LlamaClient llamaClient) {
        this.llamaClient = llamaClient;
    }

    public List<LlamaModel> listModels() {
        return llamaClient.listModels();
    }
}