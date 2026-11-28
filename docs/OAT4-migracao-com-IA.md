# OAT 4 — Migração da API MecâniQA para Spring Data JPA com IA Generativa

**Equipe:** Boa Vista · **Programa de Trainee MecâniQA 2026.2**
**Ferramenta de IA utilizada:** Claude (Anthropic), operando como agente com acesso ao repositório
**Branch de trabalho:** `oat4-migracao-jpa` → Pull Request para `main`

---

## 1. Objetivo

Migrar o backend construído na OAT 3 (JDBC puro, queries SQL manuais, Mappers de `ResultSet`,
interface própria `Repository<T, ID>`, Singletons com `getInstance()` e `try/catch` repetidos nos
Controllers) para uma versão baseada **exclusivamente** em:

- **Spring Data JPA / Hibernate**, mantendo o banco **MySQL** e o schema `database/schema.sql`;
- **Container IoC do Spring Boot** (`@Component`, `@Service`, `@Repository`, `@RestController`,
  injeção via construtor e `@Transactional`);
- **Tratamento global de exceções** com `@RestControllerAdvice` e `@ExceptionHandler`.

Todo o processo — análise, plano, refatoração, testes e verificação — foi conduzido por IA
Generativa. O papel da equipe foi fornecer contexto (enunciado, barema e repositório), definir as
regras (branch + PR, preservar endpoints) e revisar criticamente o resultado.

---

## 2. Como o trabalho foi conduzido

Seguindo a recomendação do enunciado, a migração **não** foi pedida "toda de uma vez". Cada etapa
foi feita, validada (compilação/testes) e registrada em um commit próprio na branch
`oat4-migracao-jpa`:

| # | Etapa | Commit |
|---|-------|--------|
| 0 | Análise do enunciado, do barema e do código da OAT 3; plano de migração | — |
| 1 | Dependências e `application.properties` (MySQL + JPA) | `build: adiciona Spring Data JPA e configura MySQL/Hibernate` |
| 2 | Mapeamento das entidades com annotations JPA | `feat(model): mapeia entidades com annotations JPA` |
| 3 | Repositórios Spring Data JPA e remoção do JDBC | `refactor(repository): substitui JDBC manual por Spring Data JPA` |
| 4 | Services/Mappers com DI e `@Transactional` | `refactor(service): gerenciamento de beans e DI pelo Spring` |
| 5 | `GlobalExceptionHandler` e Controllers sem `try/catch` | `refactor(controller): tratamento global de exceções com @RestControllerAdvice` |
| 6 | Testes da nova arquitetura + este documento | `test: ...` / `docs: ...` |
| 7 | Verificação em MySQL real (testes de integração + collections do Postman) | — |

---

## 3. Prompts utilizados

Os prompts abaixo foram adaptados das dicas do enunciado e enviados à IA junto com o contexto do
projeto (enunciado em PDF, barema e acesso ao repositório Git da equipe).

### Prompt 1 — Contexto inicial e plano de migração

> Atue como um arquiteto Java Sênior especialista em Spring Boot e Spring Data JPA. Aqui está o
> documento da OAT 4 e o repositório da nossa API da OAT 3 (Spring Boot 4, Gradle Kotlin DSL, MySQL,
> JDBC puro, queries SQL manuais, Mappers de ResultSet, interface `Repository<T, ID>` própria,
> Singletons com `getInstance()` e try/catch nos Controllers). Estude o documento e o código e crie
> um plano passo a passo de migração para usar exclusivamente Spring Data JPA e gerenciamento de
> beans com annotations do Spring Boot, preservando todos os endpoints REST existentes. Vamos
> trabalhar com uma branch separada e Pull Request.

**Resultado:** levantamento das 5 entidades, 4 repositórios Singleton, `ConnectionFactory`,
5 ResultSet Mappers, 21 métodos de Controller com o mesmo bloco `try/catch`, e um plano em 7 etapas.
A IA também apontou que o teste `Oat3ArchitectureTest` proibia explicitamente `@Service`,
`@Component`, JPA e `@RestControllerAdvice` e precisaria ser substituído.

### Prompt 2 — Configuração do build e do `application.properties`

> Com base no `build.gradle.kts` e no `application.properties` atuais, adicione
> `spring-boot-starter-data-jpa` mantendo o driver do MySQL e configure o datasource MySQL e as
> propriedades recomendadas do JPA/Hibernate (`ddl-auto=update`, `show-sql`, `format_sql`).
> Mantenha as variáveis de ambiente `DB_URL`, `DB_USER` e `DB_PASSWORD` que já usamos.

### Prompt 3 — Mapeamento das entidades

> Converta as classes `Peca`, `Servico`, `PedidoPecas`, `ItemPedidoPeca` e `OrdemServico` em
> entidades JPA completas, respeitando exatamente as tabelas, colunas e chaves estrangeiras do
> `database/schema.sql`. Use `@Entity`, `@Table`, `@Id`, `@GeneratedValue(strategy = IDENTITY)`,
> `@Column` e os relacionamentos `@ManyToOne`, `@OneToMany`, `@ManyToMany` e `@JoinColumn`.
> Garanta o construtor padrão exigido pelo JPA e evite loops de serialização JSON.

### Prompt 4 — Repositórios Spring Data JPA

> Substitua a interface genérica `Repository<T, ID>`, as implementações JDBC e os Mappers de
> ResultSet por interfaces `@Repository` que estendem `JpaRepository<Entidade, Long>`. Converta as
> consultas customizadas (ORDER BY e SELECT ... FOR UPDATE) em derived query methods ou `@Query`
> JPQL e liste quais arquivos antigos podem ser removidos com segurança.

### Prompt 5 — Gerenciamento de estado e injeção de dependências

> Refatore Services, Mappers de DTO e Controllers para que todo o gerenciamento de estado e
> dependências seja feito pelo Spring Boot: remova `getInstance()` e qualquer `new` de
> repositórios, services ou mappers; anote mappers e utilitários com `@Component`, serviços com
> `@Service` e controladores com `@RestController`; use injeção via construtor e `@Transactional`
> nos métodos que alteram o banco.

### Prompt 6 — Tratamento global de exceções

> Crie uma classe `GlobalExceptionHandler` com `@RestControllerAdvice` e `@ExceptionHandler` que
> mapeie `DadosInvalidosException` (400), `RecursoNaoEncontradoException` (404),
> `ConflitoDadosException` (409) e `PersistenciaException` (500) com o mesmo payload `ErroDTO` de
> hoje, e limpe todos os blocos try/catch dos Controllers.

### Prompt 7 — Revisão crítica e testes pós-migração

> Revise o projeto migrado procurando erros comuns de migração JDBC → JPA
> (LazyInitializationException, cascade, tipos do MySQL × entidades, endpoints que mudaram de
> contrato). Atualize os testes automatizados para a nova arquitetura, rode tudo contra um MySQL
> real e execute as collections do Postman da OAT 3 para validar todos os endpoints.

---

## 4. O que mudou no código

### 4.1 Configuração (`build.gradle.kts` e `application.properties`)

- Dependência `spring-boot-starter-data-jpa` (e `spring-boot-starter-data-jpa-test` nos testes).
- `spring.datasource.*` lendo `DB_URL`, `DB_USER` e `DB_PASSWORD` (mesmas variáveis da OAT 3).
- `spring.jpa.hibernate.ddl-auto=update`, `show-sql=true`, `hibernate.format_sql=true`.
- `PhysicalNamingStrategyStandardImpl` para usar os nomes exatos de `@Table`/`@Column`.
- `spring.jpa.open-in-view=false`: os Services devolvem DTOs montados dentro da transação.

### 4.2 Entidades (`model/`)

| Entidade | Tabela | Relacionamentos |
|----------|--------|-----------------|
| `Peca` | `pecas` | — |
| `Servico` | `servicos` | — |
| `PedidoPecas` | `pedidos_pecas` | `@OneToMany(mappedBy = "pedido", cascade = ALL, orphanRemoval = true)` → itens |
| `ItemPedidoPeca` | `itens_pedido_peca` | `@ManyToOne` + `@JoinColumn(pedido_codigo)` e `@JoinColumn(peca_codigo)` |
| `OrdemServico` | `ordens_servico` | `@ManyToMany` + `@JoinTable(ordem_servico_pecas)` e `@JoinTable(ordem_servico_servicos)` |

- Enums com `@Enumerated(EnumType.STRING)` (gravados como texto, compatível com os `CHECK` do schema).
- `DECIMAL(12,2)` mapeado com `precision = 12, scale = 2`.
- Datas de cadastro/atualização preenchidas por `@PrePersist` / `@PreUpdate`
  (substituem o antigo `restaurarDatas` usado pelos ResultSet Mappers).
- Construtor padrão (`protected`/`public`) em todas as entidades.
- As entidades nunca são serializadas diretamente: os Controllers retornam DTOs, o que elimina o
  risco de loop infinito no JSON.

### 4.3 Repositórios (`repository/`)

Todos são interfaces `@Repository` que estendem `JpaRepository<Entidade, Long>`:

| Antes (JDBC) | Depois (Spring Data JPA) |
|--------------|--------------------------|
| `SELECT * FROM pecas ORDER BY codigo` | derived query `findAllByOrderByCodigoAsc()` |
| `SELECT ... WHERE codigo = ? FOR UPDATE` | `@Query("SELECT p FROM PedidoPecas p WHERE p.codigo = :codigo")` + `@Lock(PESSIMISTIC_WRITE)` |
| `withItems(...)` com JOIN manual | `@EntityGraph(attributePaths = {"itens", "itens.peca"})` |
| (regra nova) peça usada em algum pedido? | derived query `PedidoPecasRepository.existsByItens_Peca_Codigo(Long)` |
| (regra nova) peça/serviço usado em alguma ordem? | derived queries `OrdemServicoRepository.existsByPecas_Codigo(Long)` e `existsByServicos_Codigo(Long)` |
| `insert/update/delete` manuais | `save`, `saveAndFlush`, `deleteById` herdados |

**Arquivos removidos:** `config/ConnectionFactory.java`, `repository/JdbcSupport.java`,
`repository/Repository.java`, `mapper/*ResultSetMapper.java` (5 arquivos) e
`JdbcSupportTemplateMethodTest.java`.

### 4.4 Beans e injeção de dependências

| Camada | Annotation | Injeção |
|--------|-----------|---------|
| Controllers | `@RestController` | recebem o Service pelo construtor |
| Services | `@Service` + `@Transactional(readOnly = true)` na classe e `@Transactional` nos métodos de escrita | recebem Repository, Mapper e `Validacao` pelo construtor |
| Mappers de DTO | `@Component` | injetados nos Services |
| `Validacao` (utilitário) | `@Component` | injetado nos Services |
| Repositórios | `@Repository` | implementados pelo Spring Data |

Não há mais `getInstance()` nem `new ...Service()` / `new ...Repository()` no código de produção.

### 4.5 Tratamento global de exceções

`exception/GlobalExceptionHandler.java` (`@RestControllerAdvice`):

| Exceção | Status | Observação |
|---------|--------|------------|
| `DadosInvalidosException` | 400 | mensagem da validação |
| `HttpMessageNotReadableException` | 400 | JSON mal formado / enum inexistente |
| `MethodArgumentTypeMismatchException` | 400 | ex.: `/api/pecas/abc` |
| `RecursoNaoEncontradoException` | 404 | |
| `ConflitoDadosException` | 409 | lançada pelos Services ao excluir peça/serviço vinculado |
| `DataIntegrityViolationException` | 409 | FK/constraint do MySQL (ex.: excluir peça usada em pedido) |
| `PersistenciaException` / `DataAccessException` | 500 | detalhes só no log, nunca na resposta |

Os 21 métodos dos Controllers passaram de ~12 linhas de `try/catch` cada para uma única linha.

---

## 5. Revisão crítica — problemas encontrados pela IA e como foram resolvidos

1. **`deleteById` do Spring Data não falha para IDs inexistentes.** Na OAT 3, excluir um registro
   inexistente retornava 404. Para manter o contrato, os Services verificam `existsById` antes de
   excluir e lançam `RecursoNaoEncontradoException`.
2. **Exclusão de registros vinculados deve continuar retornando 409 com exceção customizada.**
   Na OAT 3 o 409 vinha da tradução manual do erro de FK do MySQL para `ConflitoDadosException`.
   Agora a regra é verificada explicitamente no Service, antes do `DELETE`, com derived queries
   (`existsByItens_Peca_Codigo`, `existsByPecas_Codigo`, `existsByServicos_Codigo`). Se houver
   vínculo, o Service lança `ConflitoDadosException`, que o `GlobalExceptionHandler` converte em
   **409** com a mesma mensagem da OAT 3. Como segunda proteção (por exemplo, um vínculo criado por
   outra requisição ao mesmo tempo), o Service chama `flush()` após excluir: a FK do banco barra a
   exclusão e a `DataIntegrityViolationException` também vira **409**.
3. **`LazyInitializationException`.** Os relacionamentos são `LAZY`; a conversão para DTO acontece
   dentro do `@Transactional` do Service e os itens do pedido são buscados com `@EntityGraph`.
   Com isso foi possível desligar o `open-in-view`.
4. **`PUT` não pode recriar a entidade.** Na OAT 3 o update gerava um objeto novo. Agora o Service
   carrega a entidade gerenciada e copia os campos do DTO (`atualizarEntidade`), preservando a data
   de cadastro e os vínculos da ordem de serviço.
5. **Concorrência em pedidos.** O antigo `SELECT ... FOR UPDATE` virou `@Lock(PESSIMISTIC_WRITE)`,
   garantindo que um item não seja incluído em um pedido que está sendo marcado como `PAGO`.
6. **Compatibilidade com o schema.** O valor `PENDENDE_PAGAMENTO` (com erro de digitação) foi
   mantido no enum porque é o valor aceito pelo `CHECK` da tabela `ordens_servico`. Os testes de
   integração rodam com `ddl-auto=validate` sobre o `schema.sql` oficial, comprovando que o
   mapeamento JPA bate com o banco.

---

## 6. Verificação

| Verificação | Resultado |
|-------------|-----------|
| `./gradlew test` sem banco | ✅ testes unitários e de arquitetura passam (integração é pulada) |
| `./gradlew test` com MySQL 8.4 (`mecaniqa_test`) | ✅ 34 testes, 0 falhas |
| Collection `OAT3.postman_collection.json` (Newman) | ✅ 22 requisições, 23 asserções, 0 falhas |
| Collection `TESTES - User Story.postman_collection.json` | ✅ 22 requisições, 23 asserções, 0 falhas |
| Persistência após reiniciar a API | ✅ pedido e itens continuam no banco |
| Hibernate com `ddl-auto=update` sobre o schema existente | ✅ nenhuma alteração de tabela necessária |

Testes automatizados:

- `Oat4ArchitectureTest` — garante que não existe mais JDBC manual/Singleton, que os repositórios
  são interfaces `JpaRepository` com `@Repository`, que as entidades têm `@Entity` e construtor
  padrão, que os beans usam annotations e injeção por construtor e que os Controllers não têm
  `try/catch` nem acessam repositórios.
- `ControllerResponseTest` — MockMvc + `GlobalExceptionHandler` (400/404/409/500, 201/204).
- `ServiceValidationTest` — regras de validação com dependências injetadas (Mockito).
- `MySqlIntegrationTest` — CRUD completo, vínculos da ordem, cascade/orphanRemoval, exclusão de
  registro vinculado → `ConflitoDadosException` (409), derived queries de vínculo e
  lock pessimista concorrente, em MySQL real.

---

## 7. Como executar

```bash
# 1. Subir o MySQL (o schema.sql é aplicado automaticamente na primeira vez)
cp .env.example .env        # ajuste as senhas
docker compose up -d

# 2. Rodar a API
export DB_PASSWORD=<senha definida no .env>
./gradlew bootRun           # http://localhost:8080

# 3. Testes (unitários + arquitetura)
./gradlew test

# 4. Testes de integração em um banco separado chamado mecaniqa_test
TEST_DB_URL="jdbc:mysql://localhost:3306/mecaniqa_test?useSSL=false&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true" \
TEST_DB_USER=root TEST_DB_PASSWORD=<senha root> ./gradlew cleanTest test
```

Os endpoints são os mesmos da OAT 3 (`/api/pecas`, `/api/servicos`, `/api/pedidos-pecas`,
`/api/ordens-servico`) e podem ser testados com as collections em `postman_collections/`.

---

## 8. Mapeamento com o barema

| Critério do barema | Peso | Onde está no código |
|--------------------|------|---------------------|
| Dependências (`spring-boot-starter-data-jpa`) e conexão MySQL/Hibernate no `application.properties` | 1,00 | `build.gradle.kts`, `src/main/resources/application.properties` |
| Mapeamento completo das entidades (`@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@Column`, relacionamentos) | 2,00 | `model/Peca`, `Servico`, `PedidoPecas`, `ItemPedidoPeca`, `OrdemServico` |
| Remoção completa do JDBC legado (Connection, PreparedStatement, ResultSet, SQL manual, ResultSet Mappers, `Repository<T, ID>`) | 1,00 | arquivos removidos (seção 4.3) + `Oat4ArchitectureTest` |
| Repositórios `@Repository` estendendo `JpaRepository<T, ID>` | 1,25 | `repository/*Repository.java` |
| Derived queries / `@Query` JPQL com CRUD funcional no MySQL | 0,75 | derived queries `findAllByOrderByCodigoAsc`, `existsByItens_Peca_Codigo`, `existsByPecas_Codigo`, `existsByServicos_Codigo`; `findByIdForUpdate` (`@Query` JPQL + `@Lock`); `@EntityGraph` |
| Beans via annotations (`@Component`, `@Service`, `@Repository`, `@RestController`), sem Singletons/`new` | 1,00 | `mapper/`, `service/`, `controller/`, `Validacao` |
| Injeção de dependências (construtor) entre Controllers, Services, Mappers e Repositories | 0,75 | construtores de todos os Controllers e Services |
| Controle transacional (`@Transactional`) na camada de Service | 0,75 | `service/*Service.java` |
| `@RestControllerAdvice` + `@ExceptionHandler` substituindo os `try/catch` | 0,75 | `exception/GlobalExceptionHandler.java`, `controller/`; exceções customizadas lançadas pelos Services (`DadosInvalidos`, `RecursoNaoEncontrado`, `ConflitoDados`) |
| Arquitetura em camadas (Controller → Service → Repository com DTOs) e endpoints íntegros | 0,75 | Controllers só usam Services/DTOs; collections do Postman 100% verdes |
