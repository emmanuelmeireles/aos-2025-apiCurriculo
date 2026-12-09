# API de Currículo

API REST para gerenciamento de informações profissionais, desenvolvida como exercício de arquitetura back-end e integração com banco de dados relacional.

## Objetivo

Disponibilizar uma base estruturada para aplicações de currículo e portfólio, organizando dados profissionais por entidades e endpoints.

## Características

- API REST;
- Organização de entidades profissionais;
- Persistência em PostgreSQL;
- Separação entre camadas da aplicação;
- Base preparada para integração com aplicações web e mobile;
- Evolução orientada a boas práticas de back-end.

## Tecnologias

`Java` · `Spring Boot` · `PostgreSQL` · `REST API` · `JPA`

## Como executar

Pré-requisitos: Java 17, Docker e Docker Compose.

Na raiz do repositório, inicie o PostgreSQL local:

```bash
docker compose up -d db
```

Em outro terminal, inicie a API:

```bash
cd CurriculoApi
./mvnw spring-boot:run
```

A API ficará disponível em `http://localhost:8080`. Para parar o banco, execute `docker compose down` na raiz.

As configurações de conexão podem ser sobrescritas pelas variáveis `DATABASE_URL`, `DATABASE_USERNAME` e `DATABASE_PASSWORD`. Os valores padrão são exclusivos para desenvolvimento local; não os use em produção.

## Qualidade e testes

O diretório [`qa/`](./qa/) contém casos de teste documentados, 11 testes automatizados com REST Assured/JUnit 5, consultas SQL de validação em [`qa/sql/validar-curriculos.sql`](./qa/sql/validar-curriculos.sql) e um relatório de bug em [`qa/bugs/`](./qa/bugs/). O workflow do GitHub Actions está configurado para executar a suíte com PostgreSQL a cada push e pull request.

Com o PostgreSQL local iniciado, execute na pasta `CurriculoApi`:

```bash
./mvnw test
```

## Competências demonstradas

- Desenvolvimento back-end;
- Modelagem de dados relacionais;
- Criação e consumo de APIs REST;
- Organização de camadas;
- Integração entre serviços e aplicações consumidoras;
- Fundamentos de arquitetura de software.

## Autor

**Emmanuel Meireles Silva**  
[GitHub](https://github.com/emmanuelmeireles) · [LinkedIn](https://www.linkedin.com/in/meirelesemmanuel)
