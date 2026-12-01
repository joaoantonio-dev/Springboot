-- As 12 vagas iniciais. Sem a coluna id: quem numera é o banco, na ordem dos
-- INSERT, e a primeira vaga continua sendo a /vagas/1.
--
-- Roda a cada subida, e a vaga não tem um campo único para o ON CONFLICT
-- olhar: o WHERE NOT EXISTS só insere com a tabela vazia.
--
-- Aula 07: a coluna empresa_slug virou empresa_id. Em vez de escrever o número
-- à mão, cada linha pergunta ao banco qual é o id da empresa daquele slug. É
-- por isso que empresas.sql roda antes.
INSERT INTO vaga (titulo, descricao, area, senioridade, local, aceita_iniciante, empresa_id)
SELECT * FROM (VALUES
    ('Pessoa Desenvolvedora Front-end Júnior', 'Telas do produto em React e Next.js, pareando com gente mais experiente.', 'Front-end', 'Júnior', 'Remoto', TRUE, (SELECT id FROM empresa WHERE slug = 'aurora-tech')),
    ('Estágio em Front-end', 'Primeiro contato com HTML, CSS e JavaScript num time de agência.', 'Front-end', 'Estágio', 'Presencial · Olinda', TRUE, (SELECT id FROM empresa WHERE slug = 'mareh-digital')),
    ('Pessoa Desenvolvedora Front-end Pleno', 'Dono de features inteiras, do desenho à publicação.', 'Front-end', 'Pleno', 'Remoto', FALSE, (SELECT id FROM empresa WHERE slug = 'nuvem-rosa')),
    ('Pessoa Desenvolvedora React Júnior', 'Interface da plataforma de cursos, com foco em acessibilidade.', 'Front-end', 'Júnior', 'Híbrido · Recife', TRUE, (SELECT id FROM empresa WHERE slug = 'coral-labs')),
    ('Pessoa Desenvolvedora Java Júnior', 'APIs REST com Spring Boot, integrando transportadoras.', 'Back-end', 'Júnior', 'Remoto', TRUE, (SELECT id FROM empresa WHERE slug = 'tucano-systems')),
    ('Pessoa Desenvolvedora Back-end Pleno', 'Serviços de agendamento e faturamento, com fila e cache.', 'Back-end', 'Pleno', 'Remoto', FALSE, (SELECT id FROM empresa WHERE slug = 'aurora-tech')),
    ('Pessoa Desenvolvedora Node Pleno', 'Serviço de trilhas e progresso, em TypeScript.', 'Back-end', 'Pleno', 'Híbrido · Recife', FALSE, (SELECT id FROM empresa WHERE slug = 'coral-labs')),
    ('Analista de Dados Júnior', 'SQL, planilhas e construção de painéis para clientes do varejo.', 'Dados', 'Júnior', 'Híbrido · Recife', TRUE, (SELECT id FROM empresa WHERE slug = 'nuvem-rosa')),
    ('Estágio em Dados', 'Limpeza de base e primeiros painéis, com acompanhamento semanal.', 'Dados', 'Estágio', 'Remoto', TRUE, (SELECT id FROM empresa WHERE slug = 'nuvem-rosa')),
    ('Pessoa Engenheira de Dados Pleno', 'Pipelines de rastreamento de carga, em Python e SQL.', 'Dados', 'Pleno', 'Remoto', FALSE, (SELECT id FROM empresa WHERE slug = 'tucano-systems')),
    ('Pessoa Desenvolvedora Mobile Júnior', 'Aplicativos em React Native para clientes da agência.', 'Mobile', 'Júnior', 'Remoto', TRUE, (SELECT id FROM empresa WHERE slug = 'mareh-digital')),
    ('Pessoa Desenvolvedora Android Júnior', 'Aplicativo de agenda para as clínicas parceiras.', 'Mobile', 'Júnior', 'Presencial · Recife', FALSE, (SELECT id FROM empresa WHERE slug = 'aurora-tech'))
) AS carga (titulo, descricao, area, senioridade, local, aceita_iniciante, empresa_id)
WHERE NOT EXISTS (SELECT 1 FROM vaga);
