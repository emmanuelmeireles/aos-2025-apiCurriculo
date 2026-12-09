-- 1. Total de currículos cadastrados.
SELECT COUNT(*) AS total_curriculos
FROM curriculo;

-- 2. Quantidade de valores nulos por campo.
SELECT
    COUNT(*) FILTER (WHERE nome IS NULL) AS nomes_nulos,
    COUNT(*) FILTER (WHERE email IS NULL) AS emails_nulos,
    COUNT(*) FILTER (WHERE telefone IS NULL) AS telefones_nulos
FROM curriculo;

-- 3. Registros com nome ausente ou em branco.
SELECT id, nome, email
FROM curriculo
WHERE nome IS NULL OR BTRIM(nome) = '';

-- 4. Registros com e-mail ausente ou em branco.
SELECT id, nome, email
FROM curriculo
WHERE email IS NULL OR BTRIM(email) = '';

-- 5. E-mails duplicados, ignorando diferenças de maiúsculas e espaços externos.
SELECT LOWER(BTRIM(email)) AS email_normalizado, COUNT(*) AS ocorrencias
FROM curriculo
WHERE email IS NOT NULL AND BTRIM(email) <> ''
GROUP BY LOWER(BTRIM(email))
HAVING COUNT(*) > 1
ORDER BY ocorrencias DESC, email_normalizado;

-- 6. Telefones duplicados, ignorando valores nulos ou em branco.
SELECT BTRIM(telefone) AS telefone_normalizado, COUNT(*) AS ocorrencias
FROM curriculo
WHERE telefone IS NOT NULL AND BTRIM(telefone) <> ''
GROUP BY BTRIM(telefone)
HAVING COUNT(*) > 1
ORDER BY ocorrencias DESC, telefone_normalizado;

-- 7. Distribuição de currículos por presença de telefone.
SELECT
    CASE
        WHEN telefone IS NULL OR BTRIM(telefone) = '' THEN 'ausente'
        ELSE 'informado'
    END AS situacao_telefone,
    COUNT(*) AS quantidade
FROM curriculo
GROUP BY situacao_telefone
ORDER BY situacao_telefone;

-- 8. Revisão dos registros e sinalização de campos obrigatórios inválidos.
SELECT
    id,
    nome,
    email,
    telefone,
    (nome IS NULL OR BTRIM(nome) = '') AS nome_invalido,
    (email IS NULL OR BTRIM(email) = '') AS email_invalido
FROM curriculo
ORDER BY id;
