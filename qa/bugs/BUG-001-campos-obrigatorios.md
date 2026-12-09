# BUG-001 — API aceitava currículo sem nome ou e-mail

- **Severidade:** Média
- **Status:** Corrigido
- **Área:** `POST /api/curriculos/create`
- **Casos relacionados:** TC-API-003, TC-API-004, TC-API-005 e TC-API-006

## Descrição

Antes da correção, o endpoint de criação não validava os campos recebidos. Como resultado, requisições sem `nome`, sem `email`, com objeto vazio ou com esses valores nulos podiam ser persistidas, embora esses campos sejam necessários para identificar e contatar a pessoa.

## Como reproduzir

Enviar qualquer uma destas requisições para `POST /api/curriculos/create`:

```json
{"email":"qa@example.test","telefone":"11999990000"}
```

```json
{"nome":"Pessoa QA","telefone":"11999990000"}
```

```json
{}
```

```json
{"nome":null,"email":null,"telefone":null}
```

## Resultado esperado

Responder `400 Bad Request` e não persistir um currículo quando `nome` ou `email` estiver ausente, nulo ou em branco.

## Resultado anterior

O controller aceitava o objeto sem aplicar validação de bean antes de chamar o serviço de persistência; a requisição retornava `200 OK` e podia gravar os valores nulos.

## Correção e verificação

Adicionadas as restrições `@NotBlank` a `nome` e `email`, a dependência de validação do Spring Boot e `@Valid` no corpo do endpoint. Os quatro cenários agora são automatizados com REST Assured, verificam `400 Bad Request` e confirmam que a contagem de registros não aumentou.

| Antes | Depois |
| --- | --- |
| Campos obrigatórios ausentes ou nulos podiam ser persistidos; resposta `200 OK`. | Campos obrigatórios ausentes, nulos ou em branco recebem `400 Bad Request`; nenhum currículo é persistido. |
