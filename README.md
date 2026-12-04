
# 🛠️ Helpdesk Full-Stack com Triagem por IA (Spring Boot + React)

Aplicação **Helpdesk Full-Stack** desenvolvida para portfólio, unindo back-end em **Spring Boot (Java 21)**, persistência relacional em nuvem no **PostgreSQL (Supabase)**, triagem inteligente com **Gemini API (`gemini-3.5-flash-lite`)** e front-end em **React**, com simulação de personas (**Ana** como Funcionária e **Thiago** como Suporte) para facilitar testes rápidos em entrevistas e avaliações técnicas.

---

## ✨ Funcionalidades e Regras de Negócio

- **Triagem Automática com IA (`gemini-3.5-flash-lite`):** Na abertura do chamado, a IA analisa título e descrição para preencher automaticamente:
  - `categoria`
  - `prioridade` (`BAIXA`, `MEDIA`, `ALTA`)
  - `sugestaoUsuario` (orientação inicial para o solicitante)
  - `sugestaoSuporte` (diagnóstico/direcionamento técnico para o atendimento)

- **Alternância de Personas (Ana vs. Thiago):** Permite alternar entre a visão da **Funcionária (Ana)** e do **Suporte (Thiago)** na interface para simular o ciclo completo do chamado sem fricção.

- **Fluxo de Atendimento:**
  - Chamados nascem com status `ABERTO`, `dataCriacao` registrada e `solicitante` padrão (`"Ana"` quando não informado).
  - O suporte pode **assumir** o chamado (`EM_ANDAMENTO`, registrando `atendente` como `"Thiago"`).
  - O status pode ser atualizado (ex.: `FECHADO`).

- **Avaliação Pós-Fechamento:** A avaliação (`1` a `5`) é permitida **somente** quando o chamado está com status `FECHADO` (validada tanto na regra de negócio do back-end quanto na interface).

- **Persistência em Nuvem:** Dados armazenados no **PostgreSQL via Supabase** com Spring Data JPA / Hibernate (`ddl-auto=update`).

---

## 🧱 Stack Tecnológica

- **Back-end:** Java 21, Spring Boot (WebMVC, Data JPA, Validation), Springdoc OpenAPI (Swagger UI)
- **Banco de Dados:** PostgreSQL (hospedado no Supabase)
- **Inteligência Artificial:** Google Gemini API (`gemini-3.5-flash-lite`)
- **Front-end:** React

---

## 🗄️ Modelo de Dados (`Ticket`)

A entidade `Ticket` mapeia a tabela `tickets` com os seguintes campos principais:

| Campo | Tipo | Descrição |
| :--- | :--- | :--- |
| `id` | `Long` | Chave primária gerada automaticamente |
| `titulo` | `String` | Título do chamado (obrigatório) |
| `descricao` | `String` (`TEXT`) | Descrição detalhada do problema (obrigatória) |
| `categoria` | `String` | Categoria definida pela IA |
| `prioridade` | `String` | Prioridade definida pela IA (`BAIXA`, `MEDIA`, `ALTA`) |
| `sugestaoUsuario` | `String` (`TEXT`) | Sugestão gerada pela IA para o usuário |
| `sugestaoSuporte` | `String` (`TEXT`) | Sugestão gerada pela IA para o suporte |
| `status` | `String` | Estado atual do chamado (ex.: `ABERTO`, `EM_ANDAMENTO`, `FECHADO`) |
| `dataCriacao` | `LocalDateTime` | Data e hora da criação |
| `solicitante` | `String` | Quem abriu o chamado (padrão: `"Ana"`) |
| `atendente` | `String` | Quem assumiu/atendeu o chamado (ex.: `"Thiago"`) |
| `avaliacao` | `Integer` | Nota de `1` a `5` (apenas após `FECHADO`) |

---

## 🔌 Principais Endpoints da API (`/chamados`)

| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `POST` | `/chamados` | Cria um novo chamado, executa a triagem via IA e salva no banco (`201 Created`). |
| `GET` | `/chamados` | Lista todos os chamados cadastrados (`200 OK`). |
| `GET` | `/chamados/{id}` | Busca um chamado específico por ID (`200 OK`). |
| `PATCH` | `/chamados/{id}/status?novoStatus=FECHADO` | Atualiza o status do chamado (`200 OK`). |
| `PATCH` | `/chamados/{id}/assumir?atendente=Thiago` | Atribui o atendente e move o chamado para `EM_ANDAMENTO` (`200 OK`). |
| `PATCH` | `/chamados/{id}/avaliar?nota=5` | Registra a nota (`1`–`5`) se o chamado estiver `FECHADO` (`200 OK` ou `400 Bad Request`). |

> Com o servidor rodando em `http://localhost:8080`, a documentação interativa fica disponível em `/swagger-ui.html` (ou `/swagger-ui/index.html`).

---

## ⚙️ Configuração e Execução Local

### 1. Variáveis de Ambiente

Configure as variáveis de ambiente antes de iniciar a aplicação Spring Boot (por exemplo, em *Run > Edit Configurations > Environment variables* no IntelliJ):

```env
DB_URL=jdbc:postgresql://<HOST_DO_SUPABASE>:<PORTA>/postgres?sslmode=require
DB_USERNAME=<USUARIO_DO_BANCO>
DB_PASSWORD=<SENHA_DO_BANCO>
GEMINI_API_KEY=<SUA_CHAVE_DO_GEMINI>
```

**Observação sobre o Supabase:** Caso utilize o pooler do Supabase na porta `6543`, inclua `&prepareThreshold=0` na `DB_URL` e use o usuário no formato `postgres.<project-ref>`.

### 2. Rodando o Back-end

Na raiz do projeto, execute:

```bash
./mvnw spring-boot:run
```

No Windows, utilize:

```powershell
.\mvnw.cmd spring-boot:run
```

Ou execute diretamente pela classe `HelpdeskApplication` na IDE.

### 3. Rodando o Front-end

Na pasta do projeto React, instale as dependências e inicie o servidor de desenvolvimento:

```bash
npm install
npm run dev
```

---

## 📌 Status do Projeto

- [x] Entidade `Ticket` com solicitante, atendente e avaliacao
- [x] Endpoints de criação, listagem, busca, status, assumir e avaliar
- [x] Integração com Gemini API (`gemini-3.5-flash-lite`) e CORS liberado para desenvolvimento
- [x] Migração de H2 para PostgreSQL no Supabase
- [ ] Ajustes finais de UI/fluxo com personas (Ana / Thiago) e deploy

---

## 👨‍💻 Autor

Feito por **Samuel Monteiro**.

[LinkedIn](https://www.linkedin.com/)
