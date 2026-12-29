# Resolva

## Sobre o projeto

O **Resolva** é uma API REST desenvolvida com Java e Spring Boot para gerenciamento de chamados de manutenção e suporte técnico.

O sistema permite o registro e acompanhamento de chamados, gerenciamento de usuários, atribuição de técnicos responsáveis e controle do ciclo de vida das solicitações.

O projeto foi desenvolvido com foco em boas práticas de engenharia de software, organização arquitetural, manutenibilidade, escalabilidade e qualidade de código.

## Objetivo no portfólio

O Resolva representa um estudo prático de arquitetura de software e desenvolvimento de aplicações backend com Java e Spring Boot.

Embora possua um domínio relativamente delimitado, sua implementação explora conceitos e práticas importantes da engenharia de software:

- **Clean Architecture:** separação de responsabilidades e isolamento das regras de negócio em relação aos detalhes de infraestrutura.
- **SOLID:** aplicação dos princípios de orientação a objetos para favorecer baixo acoplamento e alta coesão.
- **Domain-Driven Design (DDD):** organização e modelagem das regras e conceitos do domínio.
- **Dependency Injection:** gerenciamento explícito das dependências entre componentes.
- **Test-Driven Development (TDD):** desenvolvimento orientado por testes.
- **Design Patterns:** utilização de padrões de projeto para solucionar problemas recorrentes de arquitetura e modelagem.
- **REST API:** construção de endpoints seguindo princípios e convenções REST.
- **Database Migrations:** gerenciamento da evolução do schema do banco de dados com Flyway.
- **Containerization:** utilização de Docker e Docker Compose para padronizar o ambiente de execução.

O principal objetivo deste projeto no portfólio é demonstrar capacidade de projetar e implementar soluções backend estruturadas, com atenção especial à arquitetura, separação de responsabilidades e qualidade técnica, indo além da simples implementação de funcionalidades.

## Tecnologias

- Java 25
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- MySQL 8.4
- Flyway
- Maven
- Docker
- Docker Compose
- JUnit
- Mockito
- Testcontainers
- Springdoc OpenAPI

## Executando o projeto

### Pré-requisitos

Antes de iniciar, é necessário ter instalado:

- Docker
- Docker Compose

### 1. Configuração das variáveis de ambiente

Na raiz do projeto, crie um arquivo chamado `.env` no seguinte modelo:

```dotenv
DB_NAME=resolva_db
DB_USERNAME=admin
DB_PASSWORD=Test123
DB_ROOT_PASSWORD=Test123

INITIAL_ADMIN_NAME=John
INITIAL_ADMIN_EMAIL=john@email.com
INITIAL_ADMIN_PASSWORD=Test@123
INITIAL_ADMIN_DEPARTMENT=IT

JWT_SECRET=your-secret-key
```

Essas variáveis são utilizadas para configurar a conexão com o banco de dados, inicializar o usuário administrador e configurar a autenticação JWT.

**Importante:** os valores apresentados são exemplos para execução local. Não utilize essas credenciais em ambientes de produção.

### 2. Inicialização com Docker Compose

Com o arquivo `.env` configurado, execute o seguinte comando na raiz do projeto:

```bash
docker compose up -d --build
```

O Docker Compose será responsável por:

1. Criar e inicializar o container do MySQL 8.4.
2. Aguardar a disponibilidade do banco de dados.
3. Construir a imagem da aplicação Spring Boot.
4. Inicializar o container da aplicação.
5. Executar as migrations do Flyway durante a inicialização.

### 3. Acessando a documentação da API

Após a inicialização dos containers, acesse a documentação interativa da API pelo navegador:

[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

A interface Swagger UI permite visualizar os endpoints disponíveis, consultar os contratos da API e executar requisições HTTP diretamente pelo navegador.

### 4. Gerenciamento dos containers

Para acompanhar os logs da aplicação:

```bash
docker compose logs -f app
```

Para verificar o estado dos containers:

```bash
docker compose ps
```

Para interromper os serviços:

```bash
docker compose down
```

Para interromper os serviços e remover também os dados persistidos do banco:

```bash
docker compose down -v
```

**Atenção:** o último comando remove o volume do MySQL e, consequentemente, os dados armazenados nele.

## Documentação

A documentação dos contratos HTTP é disponibilizada por meio do OpenAPI e pode ser acessada pela interface Swagger UI após a inicialização da aplicação.

