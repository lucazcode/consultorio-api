# Consultório API

API REST de gestão de pacientes para consultório, feita para substituir os mocks do frontend sem alterar as telas. O projeto entrega apenas o backend.

## Stack

- Java 21 e Spring Boot 3.5.16
- Spring Web, Validation, Data JPA, Security, Actuator
- Flyway para schema (Hibernate em `ddl-auto=validate`)
- PostgreSQL 16 em todos os ambientes (Docker Compose em `dev`, variáveis de ambiente em `prod`, Testcontainers nos testes)
- JWT (JJWT 0.12.6) e BCrypt
- springdoc-openapi (Swagger UI)
- JUnit 5, Mockito, MockMvc, Testcontainers
- Checkstyle (Maven Verify)
- Docker multi-stage

Sem Lombok, sem Spring Data REST, sem MapStruct e sem frontend.

## Estrutura

O código é organizado por feature (pacote `br.com.consultorio`):

```
src/main/java/br/com/consultorio
├── anotacao/        # entidade, repositório, service, controller, DTOs e mapper
├── auth/            # login, JWT, filtro, rate limiter e DTOs
├── common/          # constantes, DTOs, exceções, segurança, utilidades e validação
├── config/          # segurança, CORS, OpenAPI, propriedades e seed dev
├── paciente/        # ficha do paciente: entidade, regras, service, controller, DTOs e mapper
├── profissional/    # entidade e repositório do profissional
├── questionario/    # modelos de questionário (perguntas de texto/escolha) e, em `aplicado/`, a aplicação a pacientes
└── responsavel/     # responsável legal do paciente menor
```

Recursos:

- `src/main/resources/db/migration/V1__criar_schema.sql` e `V2__questionarios_modelos.sql`
- `src/main/resources/application.yml`, `application-dev.yml`, `application-prod.yml`
- `src/test/resources/application-test.yml`
- `docker-compose.yml` (PostgreSQL local)

## Pré-requisitos

- Java 21 ou superior
- Maven (o wrapper `mvnw` já está incluído)
- Docker (para o PostgreSQL local do perfil `dev` e para os testes de integração)

## Como executar em desenvolvimento

1. Suba o PostgreSQL local (na pasta `consultorio-api`):

```bash
docker compose up -d
```

Isso cria o banco `consultorio` (usuário `consultorio`, senha `consultorio`) em `localhost:5432`. Os dados ficam em um volume Docker e **persistem entre execuções**.

2. Suba a API.

No Windows:

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

No Linux/macOS:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

A API sobe em `http://localhost:8080`.

O perfil `dev` conecta no PostgreSQL local, cria o schema via Flyway e popula os dados de demonstração na primeira execução. Nas seguintes o seed é ignorado, porque o profissional de teste já existe.

Para voltar ao estado inicial (apaga todos os dados locais):

```bash
docker compose down -v
docker compose up -d
```

Se a porta 5432 já estiver em uso (por exemplo, por um Postgres instalado na máquina), suba o container em outra porta e aponte a API para ela:

```bash
DB_PORT=5433 docker compose up -d
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/consultorio ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Também é possível usar um PostgreSQL já instalado, sem Docker: crie o banco e defina `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD`.

### Abrindo no IntelliJ IDEA

1. `File > Open…` e selecione a pasta `consultorio-api` (a que contém o `pom.xml`).
2. Aguarde a importação do Maven (o IntelliJ baixa as dependências).
3. Confirme que o SDK do projeto é **Java 21** em `File > Project Structure > Project`.
4. Abra `src/main/java/br/com/consultorio/ConsultorioApplication.java` e execute (▶).
5. Em `Run > Edit Configurations…`, adicione `--spring.profiles.active=dev` em *Program arguments* ou defina a variável de ambiente `SPRING_PROFILES_ACTIVE=dev`.
6. Alternativamente, use o painel Maven: `consultorio-api > Plugins > spring-boot > spring-boot:run`.

O IntelliJ também reconhece os testes: clique com o botão direito em `src/test/java` e escolha **Run 'All Tests'**.

### Credenciais do seed

| Campo | Valor |
|---|---|
| E-mail | `profissional@consultorio.test` |
| Senha | `Consultorio@123` |

O seed cria 8 pacientes, sendo 3 menores de idade, e algumas anotações. Ele nunca roda em `prod`.

### Swagger e health

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Health: `http://localhost:8080/actuator/health`

O Swagger é público somente em `dev`. Em `prod` ele fica protegido.

## Endpoints

Base: `/api/v1`

| Método | Caminho | Descrição | Status |
|---|---|---|---|
| POST | `/auth/login` | Autentica e devolve o JWT | 200, 400, 401, 429 |
| GET | `/pacientes` | Lista paginada com busca por nome | 200, 401 |
| GET | `/pacientes/{id}` | Busca a ficha completa | 200, 401, 404 |
| POST | `/pacientes` | Cria a ficha | 201, 400, 401, 409 |
| PUT | `/pacientes/{id}` | Atualiza a ficha | 200, 400, 401, 404, 409 |
| DELETE | `/pacientes/{id}` | Remove a ficha e dependentes | 204, 401, 404 |
| GET | `/pacientes/{id}/anotacoes` | Lista anotações (mais recente primeiro) | 200, 401, 404 |
| POST | `/pacientes/{id}/anotacoes` | Cria anotação | 201, 400, 401, 404 |
| GET | `/questionarios` | Lista os questionários (modelos) do profissional | 200, 401 |
| GET | `/questionarios/{id}` | Busca o questionário com perguntas e alternativas | 200, 401, 404 |
| POST | `/questionarios` | Cria questionário no estilo formulário | 201, 400, 401 |
| DELETE | `/questionarios/{id}` | Exclui o questionário (aplicados são mantidos) | 204, 401, 404 |
| GET | `/pacientes/{id}/questionarios` | Lista questionários aplicados ao paciente, com respostas | 200, 401, 404 |
| GET | `/pacientes/{id}/questionarios/{aplicadoId}` | Busca um questionário aplicado | 200, 401, 404 |
| POST | `/pacientes/{id}/questionarios` | Aplica um questionário existente, com respostas | 201, 400, 401, 404 |
| DELETE | `/pacientes/{id}/questionarios/{aplicadoId}` | Exclui um questionário aplicado | 204, 401, 404 |

Todas as rotas de paciente, anotação e questionário (modelos e aplicados) exigem `Authorization: Bearer <token>`.

### Exemplo de login

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"profissional@consultorio.test","senha":"Consultorio@123"}'
```

Resposta:

```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "tipo": "Bearer",
  "expiraEm": "2026-11-30T23:57:20Z",
  "profissional": {
    "id": "e4e86249-bb78-4033-a14c-550d565304e8",
    "nome": "Dra. Helena Prado",
    "email": "profissional@consultorio.test"
  }
}
```

### Questionários

O profissional cria questionários no menu **Questionários** (rotas `/questionarios`) e depois os **aplica** a pacientes. Dentro do paciente não existe criação de questionário, apenas aplicação de um existente.

Cada pergunta tem um `tipo`:

| Tipo | Comportamento |
|---|---|
| `TEXTO` | Caixa de resposta em texto livre |
| `MULTIPLA_ESCOLHA` | Várias alternativas, apenas uma pode ser escolhida |
| `CAIXAS_SELECAO` | Várias alternativas, uma ou mais podem ser marcadas |

Criação (`POST /questionarios`). A ordem do array `perguntas` é a ordem de exibição. Perguntas de escolha exigem de 2 a 20 alternativas, sem repetição; para `TEXTO` o campo `opcoes` é ignorado. Limites: 50 perguntas, enunciado com até 500 caracteres, alternativa com até 200.

```json
{
  "titulo": "Triagem inicial",
  "descricao": "Primeira conversa",
  "perguntas": [
    { "enunciado": "Como você chegou até aqui?", "tipo": "TEXTO", "obrigatoria": true },
    { "enunciado": "Como está o seu humor?", "tipo": "MULTIPLA_ESCOLHA", "obrigatoria": true,
      "opcoes": ["Ótimo", "Regular", "Ruim"] },
    { "enunciado": "Sintomas recentes", "tipo": "CAIXAS_SELECAO", "obrigatoria": false,
      "opcoes": ["Dor de cabeça", "Cansaço", "Insônia"] }
  ]
}
```

Aplicação (`POST /pacientes/{id}/questionarios`). Cada resposta usa o `id` da pergunta devolvido por `GET /questionarios/{id}`: `texto` para `TEXTO` e `opcoesSelecionadas` (texto exato das alternativas) para os tipos de escolha. Perguntas obrigatórias precisam de resposta.

```json
{
  "questionarioId": "…",
  "respostas": [
    { "perguntaId": "…", "texto": "Preciso de ajuda com o sono" },
    { "perguntaId": "…", "opcoesSelecionadas": ["Regular"] },
    { "perguntaId": "…", "opcoesSelecionadas": ["Dor de cabeça", "Cansaço"] }
  ]
}
```

Ao aplicar, as perguntas e alternativas são **copiadas** para o questionário aplicado. Por isso excluir um questionário do menu Questionários não apaga o que já foi aplicado a pacientes (nesse caso `questionarioId` volta `null`). As exclusões (`DELETE`) são definitivas; a confirmação extra antes de excluir um questionário aplicado fica a cargo do frontend.

### Listagem e busca

```http
GET /api/v1/pacientes?busca=ana&page=0&size=10&sort=nome,asc
```

Envelope de paginação:

```json
{
  "conteudo": [
    {
      "id": "…",
      "nome": "Ana Beatriz Ferreira",
      "dataNascimento": "1992-08-30",
      "telefone": "11987654321",
      "sexo": "FEMININO",
      "menorDeIdade": false
    }
  ],
  "pagina": 0,
  "tamanho": 10,
  "totalElementos": 1,
  "totalPaginas": 1,
  "primeira": true,
  "ultima": true
}
```

Campos de ordenação permitidos: `nome`, `dataNascimento`, `criadoEm`, `atualizadoEm` e `versao`. O padrão é `nome,asc`.

## Contrato do paciente

CPF e telefone são armazenados e devolvidos somente com dígitos. `menorDeIdade` e `versao` são extensões somente-leitura ao contrato do frontend. `anotacoes` vêm da mais recente para a mais antiga e `questionarios` é o resumo dos questionários aplicados (`id`, `titulo`, `aplicadoEm`); as respostas vêm de `GET /pacientes/{id}/questionarios`.

```json
{
  "id": "9c302a1f-a3f7-444d-b6d2-a307a52cbbc0",
  "nome": "Lucas Moreira",
  "cpf": "03471248870",
  "rg": "34.567.890-1",
  "dataNascimento": "2010-08-30",
  "endereco": "Avenida Brasil, 455 — Centro, Campinas/SP",
  "telefone": "11991234567",
  "sexo": "MASCULINO",
  "email": "lucas.moreira@email.com",
  "passaPorMedico": true,
  "detalhesMedico": "Acompanhamento com psiquiatra a cada dois meses.",
  "tomaMedicacao": true,
  "detalhesMedicacao": "Sertralina 50 mg, uma vez ao dia.",
  "escolaridade": "MEDIO_INCOMPLETO",
  "motivoConsulta": "Ansiedade escolar.",
  "responsavel": {
    "nome": "Márcia Moreira",
    "cpf": "22724668340",
    "rg": "23.456.789-0",
    "dataNascimento": "1984-02-15",
    "endereco": "Avenida Brasil, 455 — Centro, Campinas/SP",
    "telefone": "11991234567",
    "sexo": "FEMININO",
    "email": "marcia.moreira@email.com"
  },
  "anotacoes": [
    {
      "id": "39fe4fdb-dab3-4665-9175-afd3369b0ff0",
      "texto": "Paciente relatou melhora no sono.",
      "criadaEm": "2026-11-23T12:00:00Z"
    }
  ],
  "questionarios": [],
  "menorDeIdade": true,
  "versao": 0
}
```

Enums:

- `Sexo`: `FEMININO`, `MASCULINO`, `OUTRO`
- `Escolaridade`: `FUNDAMENTAL_INCOMPLETO`, `FUNDAMENTAL_COMPLETO`, `MEDIO_INCOMPLETO`, `MEDIO_COMPLETO`, `SUPERIOR_INCOMPLETO`, `SUPERIOR_COMPLETO`, `POS_GRADUACAO`

### Concorrência otimista

O campo `versao` é devolvido na resposta. No `PUT`, o cliente pode enviá-lo no corpo ou pelo cabeçalho `If-Match` (aceita `0`, `"0"` ou `W/"0"`). Se a versão estiver desatualizada, a API responde `409 Conflict`. Sem versão informada, o `@Version` do JPA ainda protege a concorrência no momento do flush.

## Regras de negócio

- Nome obrigatório.
- CPF válido e único por profissional; CPF duplicado retorna `409`.
- Data de nascimento obrigatória e não futura.
- Paciente menor de 18 anos exige responsável válido e maior de idade.
- Responsável enviado para paciente adulto é descartado silenciosamente.
- `tomaMedicacao=true` exige `detalhesMedicacao`.
- `passaPorMedico=true` mantém `detalhesMedico`; caso contrário o campo é limpo.
- Telefone deve ter 10 ou 11 dígitos; pontuação é removida.
- Anotação tem limite configurável (`ANOTACAO_MAX_LENGTH`, padrão 5000) e `criadaEm` é sempre do servidor.
- Todo registro é isolado por profissional. Um paciente de outro profissional responde `404`, não `403`.
- O isolamento é aplicado em todas as consultas de paciente, anotação e questionário.

## Erros

Erros seguem RFC 7807 (`application/problem+json`), em português, com a lista `erros` quando há validação de campos. Nenhum stack trace é exposto.

```json
{
  "type": "urn:consultorio:erro:dados-invalidos",
  "title": "Dados inválidos",
  "status": 400,
  "detail": "Verifique os campos informados.",
  "instance": "/api/v1/pacientes",
  "erros": [
    { "campo": "cpf", "mensagem": "CPF inválido." }
  ]
}
```

Respostas comuns: `400` dados inválidos, `401` não autenticado/credenciais inválidas, `404` não encontrado, `409` conflito, `429` muitas tentativas de login e `500` erro interno genérico.

## Segurança

- API stateless com JWT no cabeçalho `Authorization`.
- Senhas com BCrypt.
- Login retorna mensagem genérica para e-mail inexistente ou senha errada.
- Rate limit simples por IP + e-mail (`LOGIN_MAX_TENTATIVAS`, padrão 5 por `LOGIN_JANELA`, padrão `1m`).
- CORS configurável por origem.
- Logs usam SLF4J e não incluem CPF, RG, e-mail, telefone, endereço, anotações ou dados clínicos.

## Perfis e configuração

### dev

- PostgreSQL local (`jdbc:postgresql://localhost:5432/consultorio`), via `docker-compose.yml`
- Flyway habilitado
- Seed habilitado
- Swagger público

### prod

Variáveis de ambiente obrigatórias:

| Variável | Descrição |
|---|---|
| `DB_URL` | URL JDBC do PostgreSQL |
| `DB_USER` | Usuário do banco |
| `DB_PASSWORD` | Senha do banco |
| `JWT_SECRET` | Segredo do JWT (mínimo 32 bytes) |
| `CORS_ALLOWED_ORIGINS` | Origens permitidas, separadas por vírgula |

Opcionais: `SERVER_PORT`, `JWT_EXPIRATION`, `DB_POOL_MAX`, `DB_POOL_MIN`, `ANOTACAO_MAX_LENGTH`, `LOGIN_MAX_TENTATIVAS`, `LOGIN_JANELA`.

O schema é criado exclusivamente pelo Flyway. `spring.jpa.hibernate.ddl-auto=validate` garante que as entidades correspondam às migrations.

## Docker

Build:

```bash
docker build -t consultorio-api .
```

Execução em produção:

```bash
docker run --rm -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e DB_URL="jdbc:postgresql://host:5432/consultorio" \
  -e DB_USER="consultorio" \
  -e DB_PASSWORD="senha" \
  -e JWT_SECRET="um-segredo-com-pelo-menos-32-bytes" \
  -e CORS_ALLOWED_ORIGINS="https://app.exemplo.com" \
  consultorio-api
```

## Testes e qualidade

```bash
# testes unitários
./mvnw test

# testes unitários + integração + Checkstyle + empacotamento
./mvnw verify
```

Os testes de integração (`*IT`) sobem um PostgreSQL descartável com Testcontainers, então o **Docker precisa estar em execução** para `./mvnw verify`. Eles não usam o banco do `docker compose` e não apagam seus dados. `./mvnw test` roda só os unitários e não precisa de Docker.

- Unitários: CPF, idade, telefone, normalização e regras do service.
- Integração (`*IT`): login, health, OpenAPI, CRUD de paciente, isolamento por profissional, 400/401/404/409, anotações e questionários.
- Checkstyle roda na fase `verify`.

## Integração com o frontend

1. Suba a API em `dev`.
2. Configure a URL base do frontend para `http://localhost:8080/api/v1`.
3. Faça login em `POST /auth/login` e guarde `token`.
4. Envie `Authorization: Bearer <token>` nas demais chamadas.
5. Use os campos do contrato acima. O frontend pode ignorar `menorDeIdade` e `versao`, mas deve enviar `versao` no `PUT` para aproveitar o `409`.
6. Para listagem, consuma `conteudo` e os metadados de paginação do envelope.

Origens liberadas por padrão em `dev`: `http://localhost:3000`, `http://localhost:8081`, `http://localhost:19006` e equivalentes em `127.0.0.1`.

## Limitações conhecidas

- A busca por nome usa `ContainingIgnoreCase`; acentos não são ignorados pelo PostgreSQL sem extensão (por exemplo, `unaccent`).
- A agenda e a estrutura completa de questionários não fazem parte desta versão.
- O rate limit é em memória, adequado a uma única instância. Para múltiplas instâncias, use um armazenamento compartilhado (Redis).
- O seed é apenas para desenvolvimento.

## Checklist de entrega

- [x] Projeto Spring Boot 3.5.16 com Java 21
- [x] Flyway como única fonte de schema
- [x] PostgreSQL em `dev` (Docker Compose), `prod` e testes (Testcontainers)
- [x] Login JWT, BCrypt, CORS e rate limit
- [x] CRUD e listagem paginada de pacientes com busca
- [x] Anotações e questionários básicos
- [x] Isolamento por profissional com 404
- [x] Erros RFC 7807 em português
- [x] Logs sem dados sensíveis
- [x] Testes unitários e de integração
- [x] Checkstyle no `verify`
- [x] Seed dev com 8 pacientes, 3 menores e anotações
- [x] Dockerfile multi-stage
- [x] README e `.gitignore`
