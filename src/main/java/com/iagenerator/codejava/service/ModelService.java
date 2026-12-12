package com.iagenerator.codejava.service;

import com.iagenerator.codejava.client.LlamaClient;
import com.iagenerator.codejava.client.dto.LlamaModel;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ModelService {

    private final LlamaClient llamaClient;
    private List<LlamaModel> cacheModelResponseList;
    private long cacheTime;

    public ModelService(LlamaClient llamaClient) {
        this.llamaClient = llamaClient;
        this.cacheModelResponseList = null;
        this.cacheTime = System.currentTimeMillis() - 60000;
    }

    public boolean exists(String modelId) {
        return listModels()
                .stream()
                .anyMatch(model -> model.id().equals(modelId));
    }

    public synchronized List<LlamaModel> listModels() {
        if (System.currentTimeMillis() - cacheTime < 60000) {
            if (this.cacheModelResponseList == null) {
                List<LlamaModel> resp = llamaClient.listModels();
                this.cacheModelResponseList = resp;
                this.cacheTime = System.currentTimeMillis();
                return resp;
            }else{
                return this.cacheModelResponseList;
            }
        }
        List<LlamaModel> resp = llamaClient.listModels();
        this.cacheModelResponseList = resp;
        this.cacheTime = System.currentTimeMillis();
        return resp;
    }
}