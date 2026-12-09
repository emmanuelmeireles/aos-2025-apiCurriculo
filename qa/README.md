# Qualidade da API de Currículo

## Objetivo e escopo

Este diretório reúne os casos de teste, a automação e as evidências de qualidade da API de Currículo. O escopo inicial cobre os endpoints REST existentes, suas respostas HTTP e os dados persistidos no PostgreSQL.

Nesta primeira etapa, o ambiente local e o mapa de endpoints estão documentados. Os casos de teste e a automação serão adicionados nas próximas etapas.

## Casos de teste

Os 18 casos manuais estão em [`test-cases.md`](./test-cases.md), com pré-condições, passos, resultados esperados e prioridade. Os casos de campos obrigatórios registram a diferença entre o contrato recomendado e o comportamento que a implementação atual permite.

## Endpoints mapeados

Base URL local: `http://localhost:8080`

| Método | Endpoint | Comportamento atual |
| --- | --- | --- |
| `POST` | `/api/curriculos/create` | Cria um currículo a partir do JSON enviado no corpo e retorna o registro salvo. |
| `GET` | `/api/curriculos/getCurriculo/{id}` | Retorna o currículo pelo ID ou `404` quando não encontrado. |
| `GET` | `/api/curriculos/getTotal` | Retorna a lista de currículos cadastrados. |
| `GET` | `/api/curriculos/teste` | Retorna a mensagem `API funcionando!`. |

O modelo atual contém os campos `id`, `nome`, `email` e `telefone`. Os cenários de teste devem refletir o comportamento observado da implementação; regras de validação ainda não estão definidas no modelo.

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
