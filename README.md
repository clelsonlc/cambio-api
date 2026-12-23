# 💱 Câmbio API

API RESTful desenvolvida em **Java 27** e **Spring Boot** para simulação de operações de câmbio seguindo as práticas do mercado financeiro brasileiro (**Venda**, **Compra** e **Arbitragem**), com cálculo automático de IOF usando precisão financeira (`BigDecimal` e arredondamento bancário `HALF_EVEN`), integração desacoplada para consumo de microsserviço de cotações e registro auditável do histórico em banco de dados relacional.

## 🏛️ Regras de Negócio Cambial

Seguindo a dinâmica do mercado de câmbio brasileiro, todas as operações utilizam a moeda nacional (**BRL**) como referência:

* **Venda (`VENDA`):** Conversão de moeda estrangeira para moeda nacional (ex.: `USD -> BRL`).
* **Compra (`COMPRA`):** Conversão de moeda nacional para moeda estrangeira (ex.: `BRL -> USD`).
* **Arbitragem (`ARBITRAGEM`):** Conversão entre duas moedas estrangeiras (ex.: `USD -> EUR`), executada em duas etapas obrigatórias passando pelo Real (`Estrangeira Origem -> BRL -> Estrangeira Destino`).
* **Validações:** Operações entre moedas nacionais (`BRL -> BRL`) ou entre moedas idênticas (`USD -> USD`) são rejeitadas automaticamente.

## 🚀 Tecnologias e Ferramentas

* **Linguagem:** Java 27 (Records, Switch Expressions)
* **Framework:** Spring Boot (Web, Validation, Data JPA)
* **Banco de Dados:** MySQL 8.4+
* **Versionamento de Banco (Migrations):** Flyway
* **Documentação Interativa:** Springdoc OpenAPI (Swagger UI)
* **Testes Automatizados:** JUnit 5 e Mockito
* **Observabilidade:** Logs estruturados com SLF4J / Logback
* **Contêineres:** Docker e Docker Compose
* **Gerenciador de Dependências:** Maven

## 🏗️ Arquitetura do Projeto

O projeto segue a arquitetura em camadas com desacoplamento da fonte de cotações (padrão *Ports & Adapters*):

* `controller`: Exposição dos endpoints REST, documentação OpenAPI e validação de contratos de entrada (`@Valid`).
* `service`: Regras de negócio cambiais (`VENDA`, `COMPRA`, `ARBITRAGEM`), cálculo de taxas/IOF e controle transacional (`@Transactional`).
* `client`: Contrato (`CotacaoClient`) e implementação temporária (`CotacaoStubClient`) preparados para integração futura com o microsserviço de cotações em BRL.
* `repository`: Camada de persistência com Spring Data JPA.
* `model`: Entidades mapeadas para o banco de dados relacional e `enum` `TipoOperacao`.
* `dto`: Objetos imutáveis (`record`) para transferência de dados de requisição, resposta e erros.
* `exception`: Tratamento global e padronizado de exceções HTTP (`@RestControllerAdvice`).
* `config`: Configurações de documentação OpenAPI (Swagger).

---

## ⚙️ Como Executar o Projeto

### 🐳 Opção 1: Executar com Docker (Recomendado)

Não é necessário ter Java ou MySQL instalados localmente. Com o Docker em execução, basta rodar na raiz do projeto:

```bash
docker compose up --build
```

A API estará disponível em `http://localhost:8080` e o Swagger UI em `http://localhost:8080/swagger-ui.html`.

Para encerrar os contêineres:
```bash
docker compose down
```

---

### 💻 Opção 2: Executar Localmente (Sem Docker)

#### Pré-requisitos
* JDK 27 instalado
* MySQL 8+ rodando localmente
* Maven (ou uso do wrapper `./mvnw` incluso)

#### 1. Clonar o repositório
```bash
git clone https://github.com
cd cambio-api
```

#### 2. Configurar as credenciais do banco
Crie um banco de dados vazio no MySQL chamado `cambio_db` (ou deixe o Spring criá-lo automaticamente) e configure suas credenciais via variáveis de ambiente (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `COTACAO_SERVICE_URL`) ou criando o arquivo privado `src/main/resources/application-local.properties` (baseado no modelo `application-local.properties.example`):

```properties
spring.datasource.password=sua_senha_mysql
```

#### 3. Executar a aplicação
Ative o perfil `local` na sua IDE ou execute pelo terminal:

* **Windows:**
  ```cmd
  mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local
  ```
* **Linux / Mac:**
  ```bash
  ./mvnw spring-boot:run -Dspring-boot.run.profiles=local
  ```

*O Flyway executará automaticamente os scripts de criação e evolução de tabelas e índices na inicialização.*

---

## 📖 Documentação e Endpoints (Swagger)

Com a aplicação em execução, acesse a documentação interativa no navegador para visualizar os contratos e testar os endpoints:

* **Swagger UI:** `http://localhost:8080/swagger-ui.html`

### Principais Rotas

| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/v1/cambio/converter` | Identifica o tipo de operação (`VENDA`, `COMPRA` ou `ARBITRAGEM`), calcula o IOF (1,1%) e salva a transação. |
| `GET` | `/api/v1/cambio/historico` | Retorna o histórico de operações de câmbio ordenadas da mais recente para a mais antiga. |

#### Exemplo de Requisição (`POST /api/v1/cambio/converter`)
```json
{
  "moedaOrigem": "USD",
  "moedaDestino": "BRL",
  "valor": 1000.00
}
```

#### Exemplo de Resposta (`200 OK`)
```json
{
  "moedaOrigem": "USD",
  "moedaDestino": "BRL",
  "tipoOperacao": "VENDA",
  "valorOriginal": 1000.00,
  "taxaAplicada": 5.750000,
  "iofCalculado": 63.25,
  "valorFinal": 5686.75,
  "dataHoraOperacao": "2026-12-23T14:00:00"
}
```

---

## 🧪 Executar Testes Unitários

Para rodar a suíte de testes automatizados (JUnit 5 + Mockito):
```bash
./mvnw test
```