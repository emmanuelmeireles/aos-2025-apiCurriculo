# Qualidade da API de Currículo

## Objetivo e escopo

Este diretório reúne os casos de teste e a automação da API de Currículo. O escopo cobre os endpoints REST existentes, suas respostas HTTP e os dados persistidos no PostgreSQL.

## Casos de teste

Os 18 casos estão em [`test-cases.md`](./test-cases.md), com pré-condições, passos, resultados esperados e prioridade. Onze deles têm automação de integração com REST Assured e JUnit 5, incluindo validações para `nome` e `email` obrigatórios. O bug que motivou essas validações está documentado em [`bugs/BUG-001-campos-obrigatorios.md`](./bugs/BUG-001-campos-obrigatorios.md).

## Executar os testes automatizados

Com o PostgreSQL iniciado conforme as instruções abaixo, execute na pasta `CurriculoApi`:

```bash
./mvnw test
```

Os testes iniciam a API em uma porta aleatória, enviam requisições HTTP reais e removem os currículos criados ao final de cada teste. Configure `DATABASE_URL`, `DATABASE_USERNAME` e `DATABASE_PASSWORD` caso não use o banco local padrão.

## Consultas SQL de validação

As consultas somente de leitura em [`sql/validar-curriculos.sql`](./sql/validar-curriculos.sql) verificam contagem, campos nulos/em branco e possíveis duplicidades na tabela `curriculo`. Execute-as somente em um banco autorizado; elas não alteram dados.

## Endpoints mapeados

Base URL local: `http://localhost:8080`

| Método | Endpoint | Comportamento atual |
| --- | --- | --- |
| `POST` | `/api/curriculos/create` | Cria um currículo a partir do JSON enviado no corpo e retorna o registro salvo. |
| `GET` | `/api/curriculos/getCurriculo/{id}` | Retorna o currículo pelo ID ou `404` quando não encontrado. |
| `GET` | `/api/curriculos/getTotal` | Retorna a lista de currículos cadastrados. |
| `GET` | `/api/curriculos/teste` | Retorna a mensagem `API funcionando!`. |

O modelo contém os campos `id`, `nome`, `email` e `telefone`. `nome` e `email` são obrigatórios e não podem ser vazios; `telefone` é opcional.

## Preparar o ambiente local

Na raiz do repositório, inicie o PostgreSQL:

```bash
docker compose up -d db
```

Em outro terminal, inicie a API:

```bash
cd CurriculoApi
./mvnw spring-boot:run
```

Verifique se a API está respondendo:

```bash
curl --fail http://localhost:8080/api/curriculos/teste
```

Resposta esperada: `API funcionando!`

Para encerrar o banco sem remover os dados locais:

```bash
docker compose down
```

As credenciais e configurações padrão do Compose são somente para desenvolvimento local. Para outros ambientes, configure `DATABASE_URL`, `DATABASE_USERNAME` e `DATABASE_PASSWORD` no processo da aplicação.
