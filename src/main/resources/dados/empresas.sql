-- As empresas. As vagas (vagas.sql) apontam para cinco delas: aurora-tech,
-- nuvem-rosa, mareh-digital, coral-labs e tucano-systems. Todas precisam estar
-- aqui, escritas igual, senão a vaga fica sem empresa e a API não sobe.
--
-- ON CONFLICT (slug) DO NOTHING: este arquivo roda a cada subida, e o slug é
-- único. Sem isso, a segunda subida falharia com "duplicate key".
INSERT INTO empresa (nome, slug, site, descricao) VALUES
  ('Aurora Tech', 'aurora-tech', 'https://aurora.tech', 'Empresa de tecnologia focada em soluções em nuvem e software.'),
  ('Nuvem Rosa', 'nuvem-rosa', 'https://nuvemrosa.com.br', 'Plataforma de infraestrutura digital e serviços web.'),
  ('Mareh Digital', 'mareh-digital', 'https://marehdigital.com.br', 'Agência digital de produtos web e aplicativos.'),
  ('Coral Labs', 'coral-labs', 'https://corallabs.io', 'Plataforma de cursos online, com foco em acessibilidade.'),
  ('Tucano Systems', 'tucano-systems', 'https://tucanosystems.dev', 'Sistemas de logística e integração com transportadoras.'),
  ('Harbor Sistemas', 'harbor-sistemas', 'https://harborsistemas.dev', 'Desenvolvimento de sistemas corporativos e APIs.'),
  ('Sertão Digital', 'sertao-digital', 'https://sertaodigital.com.br', 'Consultoria em dados, automação e aplicações web.'),
  ('Litoral Cloud', 'litoral-cloud', 'https://litoralcloud.io', 'Serviços de hospedagem, observabilidade e engenharia de plataforma.')
ON CONFLICT (slug) DO NOTHING;
