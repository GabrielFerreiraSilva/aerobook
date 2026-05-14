# ✈️ AeroBook - Resilient Booking Engine

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2+-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg)](https://www.postgresql.org/)
[![Testcontainers](https://img.shields.io/badge/Testcontainers-Ready-green.svg)](https://testcontainers.com/)

> **AeroBook** não é apenas um CRUD de voos. É um motor de reservas desenhado para demonstrar como lidar com a complexidade do mundo real: concorrência agressiva, integrações instáveis e processamento assíncrono.

## 🎯 Sobre o Projeto

Este projeto foi desenvolvido como um desafio técnico com o objetivo de demonstrar práticas de engenharia de software no ecossistema Spring. Em vez de focar no cadastro básico de entidades, o foco arquitetural foi direcionado para a **jornada de checkout de passagens**.

### ✨ Principais Desafios Resolvidos (Features)

*   **🛡️ Prevenção de Overbooking (Concorrência):** Implementação de *Optimistic Locking* via JPA (`@Version`) garantindo que, mesmo com muitas requisições simultâneas, nenhum voo venda mais assentos do que a capacidade permitida.
*   **🔌 Resiliência em Integrações (Tolerância a Falhas):** O gateway de pagamento externo é instável. O sistema utiliza **Resilience4J** (`@Retry` e `@CircuitBreaker`) para tentar recuperar falhas de rede. Caso o pagamento falhe definitivamente, uma lógica de compensação (Saga Pattern Coreography) devolve o assento ao estoque.
*   **⚡ Alta Performance de Leitura:** Buscas de voos são cacheadas utilizando **Redis**, reduzindo a carga no banco de dados relacional.
*   **📨 Processamento Assíncrono (Event-Driven):** A emissão do bilhete e envio de e-mails não bloqueia a thread do usuário. Eventos são disparados para o **RabbitMQ** e consumidos em background.
*   **🚨 Tratamento de Erros Padronizado:** Implementação global do RFC 7807 (Problem Details for HTTP APIs), garantindo contratos de erro claros para os consumidores da API.

---

## 🛠️ Stack Tecnológica

**Core:**
*   Java 21
*   Spring Boot 3.2+ (Web, Data JPA, Validation)

**Infraestrutura & Dados:**
*   PostgreSQL (Persistência Principal)
*   Flyway (Migração de Dados - O banco já sobe populado com voos)
*   Redis (Caching de consultas)
*   RabbitMQ (Mensageria e Eventos de Domínio)

**Resiliência & Integração:**
*   Spring RestClient / OpenFeign
*   Resilience4J

**Testes (Quality Assurance):**
*   JUnit 5 & Mockito
*   **Testcontainers** (PostgreSQL, Redis, RabbitMQ reais nos testes)
*   **WireMock** (Mock server para simular falhas no Gateway de Pagamento)

---

## 🧪 Estratégia de Testes

A base de testes foi desenhada para garantir comportamento em cenários reais, fugindo da armadilha de testar apenas repositórios em memória (H2).

1.  **Testes de Integração End-to-End:** Utilizando `Testcontainers`, os fluxos de reserva são validados batendo em instâncias Docker reais de banco de dados, cache e mensageria.
2.  **Testes de Concorrência (Multi-threading):** O cenário de *Overbooking* é testado disparando múltiplas *Threads* simultâneas com `ExecutorService` contra o mesmo voo (com apenas 1 assento), validando se apenas uma transação faz o commit e as demais recebem a `OptimisticLockingFailureException`.
3.  **Testes de Resiliência e Rollback:** O `WireMock` é utilizado para forçar *Timeouts* e erros *HTTP 500* na API de pagamentos simulada, garantindo que as políticas de Retry funcionem e que os assentos sejam devolvidos em caso de falha irreversível.

---

## 🚀 Como Executar o Projeto

### Pré-requisitos
*   [Docker](https://www.docker.com/) e Docker Compose instalados.
*   Java 21+ instalado.

### Passo a Passo

1. **Clone o repositório:**
   ```bash
   git clone https://github.com/seu-usuario/aerobook.git
   cd aerobook
   ```

2. **Suba a infraestrutura (Banco, Cache e Mensageria):**
   ```bash
   docker-compose up -d
   ```

3. **Execute a aplicação (O Flyway criará as tabelas e inserirá os voos base automaticamente):**
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Acesse a documentação interativa da API (Swagger):**
   *   Abra no seu navegador: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

---