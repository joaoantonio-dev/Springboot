-- As 12 vagas iniciais. Sem a coluna id: quem numera é o banco.
-- O WHERE NOT EXISTS só insere se a tabela estiver vazia, e assim a carga
-- não duplica as vagas a cada vez que a API sobe.
INSERT INTO vaga (titulo, descricao, area, senioridade, local, aceita_iniciante, empresa_slug)
SELECT * FROM (VALUES
                   ('Pessoa Desenvolvedora Front-end Júnior', 'Telas do produto em React e Next.js, pareando com gente mais experiente.', 'Front-end', 'Júnior', 'Remoto', TRUE, 'aurora-tech'),
                   ('Estágio em Front-end', 'Primeiro contato com HTML, CSS e JavaScript num time de agência.', 'Front-end', 'Estágio', 'Presencial · Olinda', TRUE, 'mareh-digital'),
                   ('Pessoa Desenvolvedora Front-end Pleno', 'Dono de features inteiras, do desenho à publicação.', 'Front-end', 'Pleno', 'Remoto', FALSE, 'nuvem-rosa'),
                   ('Pessoa Desenvolvedora React Júnior', 'Interface da plataforma de cursos, com foco em acessibilidade.', 'Front-end', 'Júnior', 'Híbrido · Recife', TRUE, 'coral-labs'),
                   ('Pessoa Desenvolvedora Java Júnior', 'APIs REST com Spring Boot, integrando transportadoras.', 'Back-end', 'Júnior', 'Remoto', TRUE, 'tucano-systems'),
                   ('Pessoa Desenvolvedora Back-end Pleno', 'Serviços de agendamento e faturamento, com fila e cache.', 'Back-end', 'Pleno', 'Remoto', FALSE, 'aurora-tech'),
                   ('Pessoa Desenvolvedora Node Pleno', 'Serviço de trilhas e progresso, em TypeScript.', 'Back-end', 'Pleno', 'Híbrido · Recife', FALSE, 'coral-labs'),
                   ('Analista de Dados Júnior', 'SQL, planilhas e construção de painéis para clientes do varejo.', 'Dados', 'Júnior', 'Híbrido · Recife', TRUE, 'nuvem-rosa'),
                   ('Estágio em Dados', 'Limpeza de base e primeiros painéis, com acompanhamento semanal.', 'Dados', 'Estágio', 'Remoto', TRUE, 'nuvem-rosa'),
                   ('Pessoa Engenheira de Dados Pleno', 'Pipelines de rastreamento de carga, em Python e SQL.', 'Dados', 'Pleno', 'Remoto', FALSE, 'tucano-systems'),
                   ('Pessoa Desenvolvedora Mobile Júnior', 'Aplicativos em React Native para clientes da agência.', 'Mobile', 'Júnior', 'Remoto', TRUE, 'mareh-digital'),
                   ('Pessoa Desenvolvedora Android Júnior', 'Aplicativo de agenda para as clínicas parceiras.', 'Mobile', 'Júnior', 'Presencial · Recife', FALSE, 'aurora-tech')
              ) AS carga (titulo, descricao, area, senioridade, local, aceita_iniciante, empresa_slug)
WHERE NOT EXISTS (SELECT 1 FROM vaga);