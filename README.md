# Ingredient Storage API

Sistema de gerenciamento de armazenamento de ingredientes com controle de estoque, compartimentos e histórico de movimentações.

## Arquitetura

O projeto segue uma arquitetura em camadas:

```
Controller → Service → Repository → Database
                 ↓
          Validation / DTO
```

| Camada | Responsabilidade |
|---|---|
| **Controller** | Endpoints REST, validação de entrada (`@Valid`) |
| **Service** | Lógica de negócio, validação, coordenação de repositórios |
| **Repository** | Acesso a dados via Spring Data JPA |
| **Entity** | Modelo JPA mapeando as tabelas do banco |
| **Validation** | Regras de negócio (tipo único, capacidade, troca por data) |
| **Exception** | Tratamento global de exceções com respostas padronizadas |

## Tecnologias

| Tecnologia | Versão |
|---|---|
| Java | 21 |
| Spring Boot | 4.0.6 |
| Spring Data JPA | — |
| H2 Database (in-memory) | — |
| Lombok | — |
| Maven | — |
| JUnit 5 + Mockito | Testes |

## Decisões Técnicas

- **Otimista vs Pessimista**: Locking otimista com `@Version` para evitar race conditions em entradas/saídas simultâneas, com retry de até 3 tentativas e delay de 100ms
- **H2 em memória**: Banco embutido para desenvolvimento e testes, sem dependência externa
- **DTOs separados**: Request/Response desacoplados das entidades JPA
- **Regras de negócio isoladas**: `CompartimentoValidator` com validações de tipo único, capacidade e troca por data

## Como Executar

### Pré-requisitos

- JDK 21+
- Maven 3.9+

### Passos

```bash
# Clonar o repositório
git clone <url>
cd ingredient-storage/storageApi

# Compilar e executar testes
./mvnw test

# Executar a aplicação
./mvnw spring-boot:run
```

A aplicação inicia em `http://localhost:8080`.

### H2 Console

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:ingredient-storage`
- Usuário: `sa`
- Senha: *(vazia)*

### Dados Iniciais

Ao iniciar, o sistema cria automaticamente 5 compartimentos vazios: C1, C2, C3, C4 e C5.

## Estrutura do Projeto

```
storageApi/
├── pom.xml
└── src/
    ├── main/java/com/ingredientstorage/storageApi/
    │   ├── StorageApiApplication.java
    │   ├── config/
    │   │   └── DataInitializer.java        # Cria compartimentos iniciais
    │   ├── controller/
    │   │   ├── IngredienteController.java   # Endpoints de ingredientes
    │   │   ├── CompartimentoController.java # Endpoints de compartimentos
    │   │   └── HistoricoController.java     # Endpoint de histórico
    │   ├── dto/                             # DTOs de request/response
    │   ├── entity/
    │   │   ├── Ingrediente.java
    │   │   ├── Compartimento.java
    │   │   └── HistoricoMovimentacao.java
    │   ├── enums/
    │   │   ├── TipoIngrediente.java         # SECOS, LIQUIDOS, REFRIGERADOS
    │   │   └── TipoOperacao.java            # ENTRADA, SAIDA
    │   ├── exception/                       # Exceções + GlobalExceptionHandler
    │   ├── repository/                      # Spring Data JPA repositories
    │   ├── service/
    │   │   ├── IngredienteService.java
    │   │   ├── CompartimentoService.java
    │   │   └── HistoricoService.java
    │   └── validation/
    │       └── CompartimentoValidator.java
    └── test/java/...                        # Testes unitários e de integração
```

## Testes

O projeto possui **61 testes automatizados** distribuídos em **10 classes de teste**.

### Arquitetura de Testes

| Tipo | Framework | Finalidade | Classes |
|---|---|---|---|
| **Unitário** | JUnit 5 + Mockito (`@ExtendWith`) | Testar lógica de serviço e validação com dependências simuladas | `*ServiceTest`, `*ValidatorTest`, `DataInitializerTest` |
| **Integração** | Spring Boot Test (`@SpringBootTest` + `MockMvc`) | Testar endpoints REST e tratamento de exceções com o contexto completo | `*ControllerTest`, `GlobalExceptionHandlerTest` |
| **Repositório** | `@DataJpaTest` | Testar queries JPA contra o banco H2 embutido | `IngredienteRepositoryTest` |

### Comandos

```bash
# Executar todos os testes
./mvnw test

# Executar uma classe específica
./mvnw test -Dtest=IngredienteServiceTest

# Executar um método específico
./mvnw test -Dtest=IngredienteServiceTest#cadastrar_deveRetornarResponse_quandoSucesso

# Compilar + testes + verificação completa
./mvnw verify
```

### Classes de Teste

#### Controllers (16 testes)

| Classe | Testes | Descrição |
|---|---|---|
| `IngredienteControllerTest` | 11 | CRUD de ingredientes, retirada, validações, volume |
| `CompartimentoControllerTest` | 2 | Listagem de disponíveis e disponíveis para venda |
| `HistoricoControllerTest` | 3 | Listagem com ordenação e parâmetros inválidos |

#### Services (25 testes)

| Classe | Testes | Descrição |
|---|---|---|
| `IngredienteServiceTest` | 14 | Cadastro, listagem, retirada, volume, conflitos de concorrência |
| `CompartimentoServiceTest` | 6 | Disponibilidade por tipo e espaço |
| `HistoricoServiceTest` | 5 | Listagem com ordenação ascendente/descendente, campos inválidos |

#### Repository (2 testes)

| Classe | Testes | Descrição |
|---|---|---|
| `IngredienteRepositoryTest` | 2 | Query `calcularVolumePorTipo()` com dados e vazia |

#### Exception Handler (7 testes)

| Classe | Testes | Descrição |
|---|---|---|
| `GlobalExceptionHandlerTest` | 7 | Todos os handlers: 400, 404, 409, 500, validação, payload inválido |

#### Validation (8 testes)

| Classe | Testes | Descrição |
|---|---|---|
| `CompartimentoValidatorTest` | 8 | Regras: tipo único, capacidade, troca por data |

#### Config (2 testes)

| Classe | Testes | Descrição |
|---|---|---|
| `DataInitializerTest` | 2 | Criação de compartimentos quando vazio, skipping quando populado |

#### Outros (1 teste)

| Classe | Testes | Descrição |
|---|---|---|
| `StorageApiApplicationTests` | 1 | Contexto da aplicação carrega |

## API

### Ingredientes

Base path: `/ingredientes`

---

#### `POST /ingredientes` — Cadastrar ingrediente

Cadastra um novo ingrediente em um compartimento.

**Request body:**

```json
{
  "nome": "Arroz",
  "tipo": "SECOS",
  "quantidade": 10.0,
  "compartimentoId": 1,
  "responsavel": "Chef"
}
```

**Response `201 Created`:**

```json
{
  "id": 1,
  "nome": "Arroz",
  "tipo": "SECOS",
  "quantidade": 10.0,
  "responsavel": "Chef",
  "dataCadastro": "2026-05-23T10:00:00",
  "compartimentoId": 1,
  "compartimentoNome": "C1"
}
```

**Exemplo curl:**

```bash
curl -X POST http://localhost:8080/ingredientes \
  -H "Content-Type: application/json" \
  -d '{"nome":"Arroz","tipo":"SECOS","quantidade":10.0,"compartimentoId":1,"responsavel":"Chef"}'
```

**Tipos de ingrediente:** `SECOS` (600 kg), `LIQUIDOS` (500 L), `REFRIGERADOS` (400 kg)

---

#### `GET /ingredientes` — Listar ingredientes

Retorna todos os ingredientes cadastrados.

**Response `200 OK`:**

```json
[
  {
    "id": 1,
    "nome": "Arroz",
    "tipo": "SECOS",
    "quantidade": 10.0,
    "responsavel": "Chef",
    "dataCadastro": "2026-05-23T10:00:00",
    "compartimentoId": 1,
    "compartimentoNome": "C1"
  }
]
```

**Exemplo curl:**

```bash
curl http://localhost:8080/ingredientes
```

---

#### `GET /ingredientes/{id}` — Buscar ingrediente por ID

Retorna um ingrediente específico.

**Response `200 OK`:**

```json
{
  "id": 1,
  "nome": "Arroz",
  "tipo": "SECOS",
  "quantidade": 10.0,
  "responsavel": "Chef",
  "dataCadastro": "2026-05-23T10:00:00",
  "compartimentoId": 1,
  "compartimentoNome": "C1"
}
```

**Response `404 Not Found`:**

```json
{
  "status": 404,
  "message": "Ingrediente não encontrado",
  "timestamp": "2026-05-23T10:00:00"
}
```

**Exemplo curl:**

```bash
curl http://localhost:8080/ingredientes/1
```

---

#### `POST /ingredientes/{id}/retirada` — Retirar ingrediente

Retira uma quantidade de um ingrediente.

**Request body:**

```json
{
  "quantidade": 3.0,
  "responsavel": "Chef"
}
```

**Response `200 OK`:**

```json
{
  "id": 1,
  "nome": "Arroz",
  "tipo": "SECOS",
  "quantidade": 7.0,
  "responsavel": "Chef",
  "dataCadastro": "2026-05-23T10:00:00",
  "compartimentoId": 1,
  "compartimentoNome": "C1"
}
```

**Exemplo curl:**

```bash
curl -X POST http://localhost:8080/ingredientes/1/retirada \
  -H "Content-Type: application/json" \
  -d '{"quantidade":3.0,"responsavel":"Chef"}'
```

---

#### `GET /ingredientes/volume` — Calcular volume por tipo

Retorna o volume total agrupado por tipo de ingrediente.

**Response `200 OK`:**

```json
[
  { "tipo": "SECOS", "total": 15.0 },
  { "tipo": "LIQUIDOS", "total": 20.0 }
]
```

**Exemplo curl:**

```bash
curl http://localhost:8080/ingredientes/volume
```

---

### Histórico

Base path: `/historico`

#### `GET /historico` — Listar movimentações

Retorna o histórico de movimentações com ordenação.

**Parâmetros de query:**

| Parâmetro | Tipo | Padrão | Valores válidos |
|---|---|---|---|
| `sortBy` | String | `dataHora` | `dataHora`, `tipoOperacao`, `tipoIngrediente`, `quantidade`, `responsavel` |
| `order` | String | `desc` | `asc`, `desc` |

**Response `200 OK`:**

```json
[
  {
    "id": 1,
    "dataHora": "2026-05-23T10:00:00",
    "tipoOperacao": "ENTRADA",
    "quantidade": 10.0,
    "tipoIngrediente": "SECOS",
    "responsavel": "Chef",
    "ingredienteId": 1,
    "ingredienteNome": "Arroz"
  }
]
```

**Exemplo curl:**

```bash
curl "http://localhost:8080/historico?sortBy=dataHora&order=desc"
```

---

### Compartimentos

Base path: `/compartimentos`

#### `GET /compartimentos/disponiveis` — Listar compartimentos disponíveis

Retorna compartimentos que podem armazenar um tipo e quantidade.

**Parâmetros de query:**

| Parâmetro | Tipo | Descrição |
|---|---|---|
| `tipo` | `TipoIngrediente` | Tipo de ingrediente |
| `quantidade` | Double | Quantidade necessária |

**Response `200 OK`:**

```json
[
  {
    "id": 2,
    "nome": "C2",
    "tipoAtual": null,
    "quantidadeAtual": 0.0,
    "espacoLivre": 600.0
  }
]
```

**Exemplo curl:**

```bash
curl "http://localhost:8080/compartimentos/disponiveis?tipo=SECOS&quantidade=10.0"
```

---

#### `GET /compartimentos/disponiveis-para-venda` — Listar compartimentos com estoque

Retorna compartimentos que possuem um determinado tipo com saldo disponível.

**Parâmetros de query:**

| Parâmetro | Tipo | Descrição |
|---|---|---|
| `tipo` | `TipoIngrediente` | Tipo de ingrediente |

**Response `200 OK`:**

```json
[
  {
    "id": 1,
    "nome": "C1",
    "tipoAtual": "SECOS",
    "quantidadeAtual": 10.0,
    "espacoLivre": 590.0
  }
]
```

**Exemplo curl:**

```bash
curl "http://localhost:8080/compartimentos/disponiveis-para-venda?tipo=SECOS"
```

---

### Tratamento de Erros

A API retorna erros no formato padronizado:

```json
{
  "status": 400,
  "message": "Descrição do erro",
  "timestamp": "2026-05-23T10:00:00"
}
```

| Status | Quando ocorre |
|---|---|
| **400** | Dados inválidos, validação de negócio rejeitada, saldo insuficiente |
| **404** | Recurso não encontrado (ingrediente, compartimento) |
| **409** | Conflito de concorrência — requisição simultânea detectada via optimistic locking |

**Exemplo — validação de payload (400):**

```bash
curl -X POST http://localhost:8080/ingredientes \
  -H "Content-Type: application/json" \
  -d '{"nome":""}'
```

Response:

```json
{
  "status": 400,
  "message": "Nome é obrigatório",
  "timestamp": "2026-05-23T10:00:00"
}
```

**Exemplo — conflito de concorrência (409):**

```bash
# Disparado automaticamente quando 2 requisições simultâneas
# modificam o mesmo recurso e os retries são exaustos
```

Response:

```json
{
  "status": 409,
  "message": "O recurso foi modificado por outra requisição. Tente novamente.",
  "timestamp": "2026-05-23T10:00:00"
}
```
