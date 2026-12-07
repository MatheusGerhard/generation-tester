\# Code Java — Gerador de Código com IA



Aplicação web desenvolvida com \*\*Java e Spring Boot\*\* para gerar código-fonte a partir de instruções em linguagem natural, utilizando modelos locais de inteligência artificial executados pelo \*\*llama.cpp\*\*.



O projeto tem como objetivo oferecer um ambiente para geração, análise e armazenamento de código, com métricas que permitam avaliar o desempenho do modelo utilizado.



\## Objetivos



\- Receber instruções em linguagem natural para geração de código.

\- Gerar código utilizando modelos locais no formato GGUF.

\- Exibir métricas relacionadas à geração.

\- Armazenar o histórico das solicitações e respostas.

\- Gerar diagramas UML a partir do código produzido.

\- Exportar informações e arquivos gerados.



\## Tecnologias



| Tecnologia | Finalidade |

|---|---|

| Java 21 | Linguagem principal |

| Spring Boot | Framework para a aplicação web e API REST |

| Maven | Gerenciamento de dependências e build |

| llama.cpp | Execução local do modelo de IA |

| GGUF | Formato dos modelos de linguagem |

| SQLite | Banco de dados local |

| Thymeleaf | Integração da interface web com Spring |

| PlantUML | Geração de diagramas UML |

| XMI | Representação de modelos UML |



\## Arquitetura



A aplicação utiliza uma arquitetura dividida em responsabilidades.



```text

Usuário

&#x20;  |

&#x20;  v

Interface Web

&#x20;  |

&#x20;  v

GenerationController

&#x20;  |

&#x20;  v

GenerationService

&#x20;  |

&#x20;  v

LlamaClient

&#x20;  |

&#x20;  v

llama.cpp Server

&#x20;  |

&#x20;  v

Modelo GGUF

```



\### Responsabilidades



\- \*\*Controller:\*\* recebe as requisições HTTP e retorna as respostas.

\- \*\*Service:\*\* coordena o processo de geração e calcula as métricas.

\- \*\*Client:\*\* realiza a comunicação HTTP com o servidor llama.cpp.

\- \*\*DTO:\*\* define os objetos utilizados na comunicação entre as camadas.

\- \*\*Exception:\*\* centraliza o tratamento de erros.

\- \*\*Config:\*\* concentra as configurações da aplicação.



\## Estrutura do projeto



```text

src/

├── main/

│   ├── java/com/iagenerator/codejava/

│   │   ├── config/

│   │   ├── controller/

│   │   ├── service/

│   │   ├── client/

│   │   │   └── dto/

│   │   ├── dto/

│   │   └── exception/

│   │

│   └── resources/

│       ├── static/

│       ├── templates/

│       └── application.properties/

│

└── test/

&#x20;   └── java/com/iagenerator/codejava/

```



\## Requisitos



Para executar o projeto, é necessário ter:



\- Java Development Kit (JDK) 21.

\- Maven (ou utilizar o Maven Wrapper incluído no projeto).

\- Um modelo de linguagem compatível com llama.cpp, no formato GGUF.

\- llama.cpp com o executável `llama-server`.



\## Configuração



\### 1. Configurar o servidor llama.cpp



Execute o servidor informando o caminho do modelo GGUF:



```powershell

llama-server -m "C:\\modelos\\modelo.gguf" --port 8081 --ctx-size 8192 --alias local-model

```



O servidor ficará disponível em:



```text

http://localhost:8081

```



\### 2. Configurar a aplicação



No arquivo `src/main/resources/application.properties`, configure:



```properties

llama.base-url=http://localhost:8081

llama.model=local-model

llama.context-size=8192

```



Essas propriedades definem o endereço do servidor de IA, o nome do modelo utilizado e o tamanho do contexto considerado pela aplicação.



\## Executando o projeto



Na raiz do projeto, execute:



\*\*Executar os testes:\*\*



```powershell

.\\mvnw.cmd clean test

```



\*\*Iniciar a aplicação:\*\*



```powershell

.\\mvnw.cmd spring-boot:run

```



Após iniciar, a aplicação Spring Boot estará disponível na porta padrão `8080`, salvo configuração diferente.



\## API REST



\### Gerar código



\*\*Endpoint:\*\*



```http

POST /api/generation

```



\*\*Content-Type:\*\*



```http

application/json

```



\*\*Exemplo de requisição:\*\*



```json

{

&#x20;   "prompt": "Crie uma classe Pessoa com nome e idade",

&#x20;   "language": "Java"

}

```



\*\*Exemplo de resposta:\*\*



```json

{

&#x20;   "generatedCode": "public class Pessoa { ... }",

&#x20;   "language": "Java",

&#x20;   "inputTokens": 35,

&#x20;   "outputTokens": 120,

&#x20;   "totalTokens": 155,

&#x20;   "generationTimeMs": 2500,

&#x20;   "tokensPerSecond": 48.0,

&#x20;   "contextUsagePercent": 0.43

}

```



Os valores acima são ilustrativos.



\### Métricas retornadas



| Métrica | Descrição |

|---|---|

| `inputTokens` | Tokens utilizados na entrada |

| `outputTokens` | Tokens produzidos pelo modelo |

| `totalTokens` | Total de tokens utilizados |

| `generationTimeMs` | Tempo total da requisição, em milissegundos |

| `tokensPerSecond` | Taxa estimada de geração |

| `contextUsagePercent` | Estimativa de utilização do contexto |



\## Tratamento de erros



A aplicação possui tratamento centralizado de exceções.



| Situação | HTTP Status |

|---|---|

| Requisição inválida | 400 Bad Request |

| Servidor de IA indisponível | 502 Bad Gateway |

| Erro interno | 500 Internal Server Error |



\## Funcionalidades



\### Implementação inicial



\- \[x] Estrutura inicial com Spring Boot.

\- \[x] DTOs para requisições e respostas.

\- \[x] Comunicação HTTP com llama.cpp.

\- \[x] Configuração do servidor de IA.

\- \[x] Cálculo das métricas de geração.

\- \[x] Validação das requisições.

\- \[x] Tratamento centralizado de exceções.



\### Próximas etapas



\- \[ ] Testes automatizados dos serviços.

\- \[ ] Interface web com Thymeleaf.

\- \[ ] Exibição e formatação do código gerado.

\- \[ ] Banco de dados SQLite.

\- \[ ] Histórico de gerações.

\- \[ ] Geração de diagramas PlantUML.

\- \[ ] Exportação de modelos UML em XMI.

\- \[ ] Organização de projetos e arquivos.

\- \[ ] Comparação de diferentes modelos de IA.



\## Objetivo de longo prazo



O objetivo é desenvolver uma plataforma local de geração de código assistida por inteligência artificial, permitindo experimentar diferentes modelos, linguagens de programação e configurações, além de comparar seus resultados e desempenho.



O projeto também busca integrar a geração de código à modelagem de software, utilizando diagramas UML e arquivos XMI para representar a estrutura dos programas produzidos.



\---



\*\*Status:\*\* Em desenvolvimento.



\*\*Projeto:\*\* Code Java  

\*\*Linguagem principal:\*\* Java 21  

\*\*Framework:\*\* Spring Boot

