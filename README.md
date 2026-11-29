# Leque de Vagas — a API

API do projeto da disciplina **Introdução ao Spring Boot** (NickDev). É o outro
lado do mural de vagas: o programa que guarda as vagas, as empresas e as
pessoas, e as entrega para quem pedir.

A tela que consome esta API é o
[lequedevagas-web](https://github.com/Um-Leque-de-Tecnologia/lequedevagas-web),
projeto da disciplina de Introdução ao Next.js. Os dados iniciais daqui são os
mesmos de lá.

Stack: **Spring Boot 4.1.1**, **Java 21**, Spring Data JPA (Hibernate) e
**PostgreSQL no Supabase**.

## Como rodar

Precisa de **JDK 21** e de uma conta no [Supabase](https://supabase.com).
Cada pessoa usa o **próprio banco**: a senha nunca vai para o GitHub.

1. **Clone** o repositório e entre na pasta:

   ```bash
   git clone https://github.com/joaoantonio-dev/Springboot.git
   cd Springboot
   ```

2. **Crie um projeto no Supabase** (região *South America (São Paulo)*) e
   copie a senha do banco na hora da criação: ela não é mostrada de novo.

3. No projeto, clique em **Connect** e escolha o **Session pooler** (e não a
   conexão direta, que só funciona em rede com IPv6). Anote o host, a porta, o
   database e o user.

4. **Crie o `.env`** na raiz do projeto, ao lado do `pom.xml`, a partir do
   modelo:

   ```bash
   cp .env.example .env        # Mac e Linux
   copy .env.example .env      # Windows (CMD)
   ```

   Abra o `.env` e preencha com os dados do **seu** banco:

   ```
   DB_URL=jdbc:postgresql://HOST:5432/postgres
   DB_USER=postgres.CODIGO-DO-SEU-PROJETO
   DB_PASSWORD=a-senha-do-banco
   ```

   O `.env` está no `.gitignore` e **não vai para o GitHub**.

5. **Suba a API:**

   ```bash
   ./mvnw spring-boot:run     # Mac e Linux
   mvnw.cmd spring-boot:run   # Windows
   ```

   Procure no log a linha `Started VagasApplication`. A API sobe em
   <http://localhost:8080>.

Num banco **vazio**, a API sobe sozinha: o Hibernate cria as tabelas
(`ddl-auto=update`) e o arquivo `src/main/resources/dados/vagas.sql` carrega as
12 vagas iniciais, só quando a tabela está vazia. Não é preciso rodar SQL à mão.

Depois de subir, abra o `requisicoes.http` e clique em **Send Request** em cima
de cada chamada. O IntelliJ roda direto; no VS Code, instale a extensão REST
Client.

### Se der erro ao subir

| O que aparece | O que é |
| --- | --- |
| `'url' must start with "jdbc"` | O `.env` não foi encontrado. Ele fica na raiz, com o nome exato `.env`, e o comando precisa rodar na pasta do projeto. |
| `password authentication failed` | Senha ou usuário errados. O usuário do pooler é `postgres.` mais o código do projeto. |
| `UnknownHostException`, ou a subida demora e falha | Foi usada a conexão direta em vez do **Session pooler**, ou o projeto do Supabase está pausado (botão **Restore** no painel). |
| `Failed to configure a DataSource` | O `application.properties` está sem as linhas do banco. |

## A equipe

Cada pessoa carrega uma frente, e o `git log` mostra quem fez o quê.

| Frente | Pessoa | Recurso | Arquivos |
| --- | --- | --- | --- |
| 1 | Filipe Fernandes | Vaga | `Vaga`, `VagaEntrada`, `VagaResposta`, `VagaRepository`, `VagaService`, `VagaController` |
| 2 | João Antonio | Empresa | `Empresa`, `EmpresaEntrada`, `EmpresaRepository`, `EmpresaService`, `EmpresaController` |
| 3 | Luis Guilherme | Pessoa | `Pessoa`, `PessoaRepository`, `PessoaService`, `PessoaController` |
| 4 | Guilherme Santana | Busca e números | `BuscaService`, `BuscaController`, `EstatisticasService`, `EstatisticasController`, `Contagem` |

A frente 4 não tem recurso próprio: ela consulta o `VagaRepository` da frente 1.
Buscar e contar é uma responsabilidade, não uma tabela.

A **base do banco** (dependências JPA, `.env`, `application.properties` e a
migração da Vaga para o PostgreSQL) foi feita por Guilherme Santana na aula 05.

## O que a API faz hoje

| Rota | Frente | O que devolve |
| --- | --- | --- |
| `GET /vagas` | 1 | as vagas, do banco (200) |
| `GET /vagas/{id}` | 1 | a vaga (200) · `404` se o id não existe |
| `POST /vagas` | 1 | cria (201, com `Location`) · `400` se os dados forem inválidos |
| `PUT /vagas/{id}` | 1 | troca os dados (200) · `404` se o id não existe |
| `DELETE /vagas/{id}` | 1 | apaga (204) · `404` se o id não existe |
| `GET /vagas/busca` | 4 | vagas filtradas no banco (200, inclusive `[]`) · `400` se um filtro passar de 60 caracteres |
| `GET /estatisticas` | 4 | os números do catálogo, contados no banco |
| `GET /empresas` · `GET /empresas/{slug}` | 2 | empresas, em memória (200) · `404` no slug que não existe |
| `POST /empresas` · `DELETE /empresas/{slug}` | 2 | cria (201, com `Location`) · apaga (204 ou 404) |
| `GET /pessoas` · `GET /pessoas/{id}` | 3 | pessoas, em memória (a rota por id devolve uma lista) |

### Estado de cada frente

| Frente | Estado |
| --- | --- |
| 1 · Vaga | No banco (PostgreSQL), com DTOs de entrada e saída, validação e erros padronizados. |
| 2 · Empresa | CRUD parcial, ainda em memória. Migração para o banco: a cargo da frente 2. |
| 3 · Pessoa | Leitura, ainda em memória. O CRUD e a migração para o banco: a cargo da frente 3. |
| 4 · Busca e números | No banco (veja a seção abaixo). Os filtros por empresa e tecnologia, e o `porEmpresa`, dependem do relacionamento entre Vaga, Empresa e Tecnologia (aula 07). |

> Este quadro precisa ser atualizado por cada pessoa quando a sua frente entrar
> na `main`.

## Frente 4 · busca e estatísticas

### Busca: de Java para o banco

**Antes (aula 05):** `GET /vagas/busca?area=Dados` fazia um `select` **sem
`where`**. O banco devolvia todas as vagas e o Java descartava as que não
serviam (12 linhas lidas para devolver 3).

**Agora (aula 08):** os três filtros estão no `where` do `select`, num `@Query`
em JPQL no `VagaRepository`. Voltam só as vagas que servem. O SQL que o
Hibernate escreve, visto no log:

```sql
select v1_0.id, v1_0.aceita_iniciante, v1_0.area, ...
from vaga v1_0
where (? is null or lower(v1_0.area) = lower(cast(? as varchar)))
  and (? is null or lower(v1_0.senioridade) = lower(cast(? as varchar)))
  and (? is null or v1_0.aceita_iniciante = ?)
order by v1_0.id
```

Os filtros:

| Parâmetro | Tipo | Regra |
| --- | --- | --- |
| `area` | texto | opcional · sem diferença entre maiúsculas e minúsculas · no máximo 60 caracteres |
| `senioridade` | texto | opcional · sem diferença entre maiúsculas e minúsculas · no máximo 60 caracteres |
| `aceitaIniciante` | `true` ou `false` | opcional |

- Sem nenhum filtro, a busca devolve **todas as vagas** (200).
- Sem resultado, devolve `[]` com **200**: procurar e não achar não é erro.
  Pedir um id que não existe é que dá 404.
- Filtro com mais de 60 caracteres responde **400** (`@Size`).

### Estatísticas: contadas pelo banco

`GET /estatisticas` não traz mais as vagas para o Java contar. Cada número é uma
consulta do banco:

| Campo | Consulta |
| --- | --- |
| `totalDeVagas` | `select count(*) from vaga` |
| `aceitamIniciante` | `select count(v1_0.id) from vaga where aceita_iniciante = ?` |
| `porArea` | `select area, count(id) from vaga group by area order by area` |
| `porSenioridade` | `select senioridade, count(id) from vaga group by senioridade order by senioridade` |

Voltam poucas linhas (uma por área, uma por senioridade), e não a tabela
inteira. As contagens por área e por senioridade somam o `totalDeVagas`.

## Mudanças de contrato

O que quem consome a API (como o front-end) precisa saber:

1. **O `id` da vaga agora é um número** (`"id": 1`), gerado pelo banco. Antes era
   um texto (`"1"`, ou um UUID nas vagas criadas).
2. **`GET /vagas/{id}` com um id que não existe responde `404`.** Com um id que
   não é número (`/vagas/abc`), responde `400`.
3. **`POST` e `PUT` de vaga recusam dados inválidos** com `400`, num corpo no
   formato Problem Details, com a lista de campos (`campos`).
4. **`GET /vagas/busca` devolve `VagaResposta`**, o mesmo formato do `GET /vagas`
   (sem `descricao`), e não mais a entidade inteira.
5. **`GET /vagas/busca` responde `400`** quando `area` ou `senioridade` passam de
   60 caracteres.
6. **`GET /estatisticas`** mantém os mesmos campos; as chaves saem sempre na mesma
   ordem e, dentro de `porArea` e `porSenioridade`, em ordem alfabética.

## As decisões da equipe

Decisões da frente 4, com o porquê:

- **`BuscaController` separado do `VagaController`.** Os dois respondem em
  `/vagas`, mas são arquivos diferentes, de pessoas diferentes: assim não há
  conflito de merge entre as frentes 1 e 4. O Spring aceita dois controllers no
  mesmo caminho base, e `/vagas/busca` (literal) ganha de `/vagas/{id}`
  (variável).
- **Filtro opcional com `@Query`, e não com *query method*.** Num método como
  `findByArea(area)`, um parâmetro `null` significa "procure quem não tem área",
  e a busca sem filtro devolveria `[]`. Com `(:x is null or ...)`, o filtro que
  não veio simplesmente não restringe nada.
- **`cast(:x as String)` dentro do `lower`.** No PostgreSQL todo parâmetro tem
  tipo. Quando o filtro não vem, o `null` chega sem tipo e `lower` falha com
  erro 500. O `cast` diz que é texto.
- **`@Size` sem `@Validated` na classe.** O Spring já valida parâmetros de
  controller sozinho. Com `@Validated`, o erro viraria uma exceção diferente e
  responderia 500.
- **Contagem como projeção (`Contagem`).** O `group by` devolve linhas que não
  são uma entidade; um `record` com `select new` dá o formato da resposta sem
  criar tabela.
- **`LinkedHashMap` nas estatísticas.** Com `Map.of`, a ordem das chaves muda a
  cada subida. O `LinkedHashMap` mantém a ordem escrita.
- **A senha do banco fica no `.env`**, fora do GitHub; o repositório traz só o
  modelo `.env.example`.

## Estrutura

```
.env.example                     modelo do .env (sem senha)
requisicoes.http                 as chamadas, com o status esperado em cada título
idempotencia.http                a evidência da frente 3 (PUT e DELETE são idempotentes, POST não)
pom.xml                          Spring Boot 4.1.1, Java 21
src/main/
├── java/br/edu/faculdade/vagas/
│   ├── VagasApplication.java
│   ├── Vaga.java                frente 1 · entidade JPA
│   ├── VagaEntrada.java         frente 1 · o que o cliente manda
│   ├── VagaResposta.java        frente 1 · o que a API devolve
│   ├── VagaRepository.java      frente 1 · Spring Data JPA (+ consultas da frente 4)
│   ├── VagaService.java
│   ├── VagaController.java
│   ├── Empresa*.java            frente 2
│   ├── Pessoa*.java             frente 3
│   ├── BuscaService.java        frente 4 · a busca com filtros no banco
│   ├── BuscaController.java     frente 4 · GET /vagas/busca
│   ├── EstatisticasService.java frente 4 · contagens com group by
│   ├── EstatisticasController.java
│   ├── Contagem.java            frente 4 · uma linha de group by
│   ├── RecursoJaExiste.java
│   └── TratadorDeErros.java     erros em Problem Details
└── resources/
    ├── application.properties
    └── dados/
        └── vagas.sql            carga inicial das 12 vagas
```

Tudo fica no mesmo pacote da `Application`, que é o que o `@ComponentScan`
embutido no `@SpringBootApplication` enxerga.

## Ainda não tem

- Relacionamento entre Vaga, Empresa e Tecnologia no banco (aula 07).
- Paginação do `GET /vagas` (desafio da aula 08).
- Candidatura de pessoas a vagas.
- Login e JWT, Swagger, testes, Docker, deploy e tela (não fazem parte desta
  etapa).
