
package com.iagenerator.codejava.controller;
import jakarta.validation.Valid;
import com.iagenerator.codejava.dto.GenerationRequest;
import com.iagenerator.codejava.dto.GenerationResponse;
import com.iagenerator.codejava.service.GenerationService;
import org.springframework.web.bind.annotation.*;

//Pessoa faz a requisição para /api/generation
@RestController
@RequestMapping("/api/generation")
public class GenerationController {

    private final GenerationService generationService;

    //Qualquer classe com a tag @RestController, @Repository, @Service etc
    //é criada automaticamente na subida da API, como o GenerationService é um
    //@Service, quando é criada a classe do GenerationController ele já é imbutido
    //como um atributo. Isso é injeção de dependência, quando o GenerationService
    //não inicia, o GenerationController também não
    public GenerationController(GenerationService generationService) {
        this.generationService = generationService;
    }

    // O POST para /api/generation chama essa função
    @PostMapping
    public GenerationResponse generate(
            //O POST para /api/generation espera uma body da requisição como
            //um formulário GenerationRequest válido, se for inválido ele cancela a requisição
            @Valid @RequestBody GenerationRequest request
            //GenerationRequest é formado por String prompt e String prog_language
            //Exemplo de body válido:
            //{"prompt":"Monte um algoritmo de inseção em árvore B+", "prog_language":"C"}
    ) {
        //Ele retorna o resultado de generationService.generate() do request
        return generationService.generate(request);
    }
}
