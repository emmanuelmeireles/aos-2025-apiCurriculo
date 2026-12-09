# Casos de teste — API de Currículo

## Convenções

- **Base URL:** `http://localhost:8080`
- **Prioridade:** P1 = fluxo essencial; P2 = importante; P3 = complementar.
- Use valores exclusivos por execução (por exemplo, um e-mail com sufixo de data/hora) para não confundir registros.
- Para os casos de banco vazio, use um banco isolado. Não apague dados de um ambiente compartilhado.
- **Contrato recomendado para os casos de obrigatoriedade:** `nome` e `email` são obrigatórios; `telefone` é opcional. Confirmar essa regra com o responsável pelo produto antes de tratá-la como requisito definitivo.
- A implementação atual não tem validações de campos no modelo ou no controller. Assim, os casos que esperam `400` por campos ausentes/nulos são critérios recomendados e devem evidenciar a lacuna atual, não uma validação já existente.
- A API atualmente responde `200 OK` ao criar um registro; os casos abaixo registram esse comportamento, sem pressupor `201 Created`.

## Casos

Os cenários marcados com **Automatizado** têm cobertura em `CurriculoApi/src/test/java/com/example/CurriculoApi/CurriculoApiIntegrationTests.java` e são executados com REST Assured e JUnit 5.

| ID | Cenário | Pré-condições | Passos | Resultado esperado | Prioridade |
| --- | --- | --- | --- | --- | --- |
| TC-API-001 | Criar currículo com todos os campos válidos (**Automatizado**) | API e banco disponíveis. | Enviar `POST /api/curriculos/create` com `{"nome":"Pessoa QA","email":"qa-<id>@example.test","telefone":"11999990000"}`. | `200 OK`; resposta contém `id` gerado e os três valores enviados. | P1 |
| TC-API-002 | Criar currículo sem telefone | API e banco disponíveis; telefone é opcional no contrato recomendado. | Enviar `POST /api/curriculos/create` com `{"nome":"Pessoa QA","email":"qa-<id>@example.test"}`. | `200 OK`; resposta contém `id`, `nome` e `email`; `telefone` é nulo ou ausente na representação JSON. | P2 |
| TC-API-003 | Rejeitar criação sem nome | API e banco disponíveis. | Enviar `POST /api/curriculos/create` com `{"email":"qa-<id>@example.test","telefone":"11999990000"}`. | Contrato recomendado: `400 Bad Request` e nenhum registro persistido. **Gap atual:** não há validação declarada; a implementação pode aceitar e salvar `nome` nulo. | P1 |
| TC-API-004 | Rejeitar criação sem e-mail | API e banco disponíveis. | Enviar `POST /api/curriculos/create` com `{"nome":"Pessoa QA","telefone":"11999990000"}`. | Contrato recomendado: `400 Bad Request` e nenhum registro persistido. **Gap atual:** não há validação declarada; a implementação pode aceitar e salvar `email` nulo. | P1 |
| TC-API-005 | Rejeitar objeto sem campos | API e banco disponíveis. | Enviar `POST /api/curriculos/create` com `{}`. | Contrato recomendado: `400 Bad Request` e nenhum registro persistido. **Gap atual:** a implementação não valida campos obrigatórios e pode aceitar o objeto vazio. | P1 |
| TC-API-006 | Rejeitar valores nulos para campos obrigatórios | API e banco disponíveis. | Enviar `POST /api/curriculos/create` com `{"nome":null,"email":null,"telefone":null}`. | Contrato recomendado: `400 Bad Request` e nenhum registro persistido. **Gap atual:** não há validação declarada para esses valores. | P2 |
| TC-API-007 | Rejeitar JSON malformado (**Automatizado**) | API disponível. | Enviar `POST /api/curriculos/create` com corpo `{"nome":`. | `400 Bad Request`; a resposta não deve indicar criação bem-sucedida. | P1 |
| TC-API-008 | Rejeitar corpo vazio | API disponível. | Enviar `POST /api/curriculos/create` sem corpo. | `400 Bad Request`; nenhum currículo é criado. | P2 |
| TC-API-009 | Rejeitar tipo inválido para o ID enviado | API disponível. | Enviar `POST /api/curriculos/create` com `{"id":"id-invalido","nome":"Pessoa QA","email":"qa-<id>@example.test","telefone":"11999990000"}`. | `400 Bad Request` por incompatibilidade de tipo; nenhum currículo é criado. | P2 |
| TC-API-010 | Consultar currículo existente (**Automatizado**) | Existe um currículo criado com dados conhecidos. | Enviar `GET /api/curriculos/getCurriculo/{id}` usando o ID criado. | `200 OK`; resposta contém o ID e os mesmos valores persistidos. | P1 |
| TC-API-011 | Consultar ID inexistente (**Automatizado**) | API disponível; escolher ID que não existe. | Enviar `GET /api/curriculos/getCurriculo/{id}` para esse ID. | `404 Not Found`. | P1 |
| TC-API-012 | Consultar com ID não numérico (**Automatizado**) | API disponível. | Enviar `GET /api/curriculos/getCurriculo/abc`. | `400 Bad Request` por falha na conversão do parâmetro de caminho. | P2 |
| TC-API-013 | Consultar com ID negativo inexistente | API disponível; não há registro com ID negativo. | Enviar `GET /api/curriculos/getCurriculo/-1`. | `404 Not Found`; a API não retorna outro currículo. | P3 |
| TC-API-014 | Listar currículos quando não há registros | Banco isolado sem currículos. | Enviar `GET /api/curriculos/getTotal`. | `200 OK` com lista JSON vazia (`[]`). | P2 |
| TC-API-015 | Listar currículos cadastrados (**Automatizado**) | Existe ao menos um currículo criado com dados conhecidos. | Enviar `GET /api/curriculos/getTotal`. | `200 OK` com uma lista que inclui o registro criado; cada item contém seu ID. Não exigir ordenação, pois ela não está definida no endpoint. | P1 |
| TC-API-016 | Verificar endpoint de saúde (**Automatizado**) | API disponível. | Enviar `GET /api/curriculos/teste`. | `200 OK` com o texto `API funcionando!`. | P1 |
| TC-API-017 | Confirmar persistência após criar | API e banco disponíveis. | Criar um currículo válido pelo `POST`; em seguida, consultar o ID retornado pelo `GET /api/curriculos/getCurriculo/{id}`. | O `GET` retorna `200 OK` e os valores enviados no `POST`, confirmando leitura do registro persistido. | P1 |
| TC-API-018 | Confirmar persistência após reiniciar a API | Existe um currículo de teste criado; banco PostgreSQL permanece ativo durante o reinício. | Reiniciar somente a aplicação e consultar o currículo pelo ID usando `GET /api/curriculos/getCurriculo/{id}`. | `200 OK` com os mesmos dados; reiniciar a aplicação não remove o registro do banco. | P2 |

## Dados de teste e limpeza

Prefira usar `example.test` e e-mails exclusivos por execução. Se precisar remover um registro de teste, confirme o e-mail exato e execute a exclusão somente no banco local de QA:

```sql
DELETE FROM curriculo
WHERE email = 'qa-<id>@example.test';
```

Não execute a limpeza em banco compartilhado ou de produção.
