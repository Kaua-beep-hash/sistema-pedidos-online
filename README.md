# Sistema de Pedidos Online

API REST para gerenciamento de **clientes**, **produtos** e **pedidos**, com controle de estoque e regras de negócio, construída com Spring Boot 3, JPA/Hibernate e banco H2 em memória.

## Stack
- Java 17
- Spring Boot 3.2.5 (Web, Data JPA, Validation)
- H2 (banco em memória)
- Lombok
- springdoc-openapi (Swagger UI)
- JUnit 5 + Mockito + MockMvc

## Estrutura de pacotes
```
com.exemplo.pedidos
├── controller/      endpoints REST
├── service/         interfaces de regra de negócio
│   └── impl/        implementações
├── repository/      repositórios Spring Data JPA
├── model/           entidades JPA
├── dto/             objetos de request/response
├── mapper/          conversão entidade <-> DTO
├── exception/       exceções customizadas + handler global
└── config/          Swagger e carga inicial de dados
```

## Como executar

1. Tenha o JDK 17+ e o Maven instalados.
2. Na raiz do projeto, execute:
   ```bash
   mvn spring-boot:run
   ```
3. A aplicação sobe em `http://localhost:8080`.

### Swagger / OpenAPI
- UI: `http://localhost:8080/swagger-ui.html`
- JSON: `http://localhost:8080/api-docs`

### Console do H2
- `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:pedidosdb`
- Usuário: `sa` / Senha: (vazio)

## Dados iniciais
Ao iniciar, alguns clientes e produtos de exemplo são carregados automaticamente (ver `config/DataLoaderConfig.java`), facilitando os primeiros testes manuais via Swagger ou Postman.

## Regras de negócio implementadas
- Validação de estoque na criação e na confirmação do pedido.
- Débito de estoque ao confirmar um pedido; devolução ao cancelar um pedido já confirmado.
- Bloqueio de exclusão de cliente com pedidos vinculados.
- Bloqueio de exclusão de produto vinculado a algum item de pedido.
- Recálculo automático do valor total do pedido a cada alteração de itens.

### Máquina de status do pedido
```
PENDENTE  --confirmar-->  CONFIRMADO  --entregar-->  ENTREGUE
   |                          |
   +--cancelar--> CANCELADO <-+--cancelar (devolve estoque)
```
- Só é possível confirmar pedidos `PENDENTE`.
- Só é possível entregar pedidos `CONFIRMADO`.
- Pedidos `ENTREGUE` não podem ser cancelados.

## Testes
Execute toda a suíte com:
```bash
mvn test
```
Inclui:
- **Testes unitários** (Mockito) dos serviços de Cliente, Produto e Pedido — casos de sucesso e de erro (estoque insuficiente, cliente/recurso não encontrado, exclusões bloqueadas, débito/devolução de estoque).
- **Testes de integração** (MockMvc + H2, perfil `test`) cobrindo: criação de pedido com sucesso, criação com estoque insuficiente, listagem paginada de pedidos e exclusão de cliente bloqueada por regra de negócio.

## Exemplos de chamadas

**Criar cliente**
```http
POST /api/clientes
Content-Type: application/json

{
  "nome": "Maria Silva",
  "email": "maria.silva@email.com",
  "telefone": "(61) 99999-0001"
}
```

**Criar produto**
```http
POST /api/produtos
Content-Type: application/json

{
  "nome": "Mouse Sem Fio",
  "descricao": "Mouse ergonômico",
  "preco": 129.90,
  "quantidadeEstoque": 50
}
```

**Criar pedido**
```http
POST /api/pedidos
Content-Type: application/json

{
  "clienteId": 1,
  "itens": [
    { "produtoId": 1, "quantidade": 2 }
  ]
}
```

**Confirmar pedido** (debita o estoque)
```http
PATCH /api/pedidos/1/status
Content-Type: application/json

{ "status": "CONFIRMADO" }
```

**Listar pedidos paginados, filtrando por status**
```http
GET /api/pedidos?status=CONFIRMADO&page=0&size=10&sort=dataPedido,desc
```

## Formato de erro padronizado
```json
{
  "timestamp": "2026-06-18T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Produto não encontrado com id 5",
  "path": "/api/produtos/5"
}
```
Para erros de validação (`400`), o corpo inclui também um campo `errors` com o mapa `campo -> mensagem`.
