# 🛠️ Helpdesk com Triagem Inteligente (Spring Boot + Gemini)

API de um sistema de chamados de suporte de TI feita em **Java 21** e **Spring Boot**, integrada com a API do **Google Gemini (`gemini-3.8-flash`)**.

A ideia aqui foi ir além de um CRUD comum de chamados: quando alguém abre um ticket informando apenas o título e a descrição do problema, o próprio back-end envia essas informações para a IA analisar e já devolve o chamado classificado por **categoria** e **prioridade**, além de gerar **duas dicas diferentes**:

- **Uma orientação simples para o usuário:** tentar resolver ou adiantar algo sozinho.
- **Uma análise mais técnica para o suporte:** explicando o que foi instruído ao usuário e indicando possíveis verificações técnicas.

---

## 💡 O que o sistema faz na prática

### Criação de chamado com IA (`POST /chamados`)

- O front-end envia apenas `titulo` e `descricao`.
- O servidor força o status inicial como `ABERTO`.
- A data e a hora de criação são registradas automaticamente.
- O Gemini analisa o problema e preenche:
    - `categoria`
    - `prioridade`
    - `sugestaoUsuario`
    - `sugestaoSuporte`

**Modo de segurança (Fallback):** se a chave da API não estiver configurada na máquina ou a chamada ao Gemini falhar, o sistema não quebra. O chamado é criado normalmente com valores padrão (`GERAL` / `MEDIA`).

### Listagem e busca

- `GET /chamados`: consulta todos os chamados.
- `GET /chamados/{id}`: consulta os detalhes de um chamado específico.

### Atualização de status

- `PATCH /chamados/{id}/status`: permite alterar o andamento do chamado.

Status disponíveis:

- `ABERTO`
- `EM_ANDAMENTO`
- `FECHADO`

### Swagger UI integrado

Permite testar todos os endpoints diretamente no navegador, sem precisar montar requisições manualmente.

---

## 🧰 Stack utilizada

- **Java 21**
- **Spring Boot 4.2.0**
- Spring WebMVC
- Spring Data JPA
- Spring Validation
- RestClient (para consumir a API do Google Gemini)
- H2 Database (banco em memória para rodar e testar rapidamente)
- Springdoc OpenAPI (Swagger UI)
- Google Gemini API (`gemini-3.8-flash`)

---

## ▶️ Como rodar na sua máquina

### 1. Clone o repositório

```bash
git clone https://github.com/SamuelMontt/helpdesk.git
cd helpdesk
```

### 2. Configure sua chave do Gemini

Por segurança, minha chave de API não vai para o GitHub.

Se você rodar o projeto sem configurar uma chave, ele vai funcionar normalmente, mas utilizará o modo padrão (fallback `GERAL` / `MEDIA`).

Para ver a triagem com IA funcionando de verdade:

1. Crie uma chave gratuita no [Google AI Studio](https://aistudio.google.com/).
2. Adicione a variável de ambiente `GEMINI_API_KEY` na sua máquina ou na sua IDE.

**IntelliJ IDEA:**

Acesse `Run > Edit Configurations... > Environment variables` e adicione:

```text
GEMINI_API_KEY=sua_chave_aqui
```

**PowerShell (Windows):**

```powershell
$env:GEMINI_API_KEY="sua_chave_aqui"
```

**Linux / macOS:**

```bash
export GEMINI_API_KEY="sua_chave_aqui"
```

### 3. Inicie a aplicação

Entre na pasta do projeto e rode:

```bash
./mvnw spring-boot:run
```

Ou execute diretamente pela classe `HelpdeskApplication.java` no IntelliJ IDEA ou Eclipse.

### 4. Acesse o Swagger

Quando a aplicação estiver rodando, abra o navegador e acesse:

[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

---

## 📌 Endpoints principais

| Método | Rota | O que faz |
|---|---|---|
| `POST` | `/chamados` | Cria um chamado com triagem inteligente |
| `GET` | `/chamados` | Lista todos os chamados |
| `GET` | `/chamados/{id}` | Busca um chamado específico pelo ID |
| `PATCH` | `/chamados/{id}/status?novoStatus=FECHADO` | Atualiza o status do chamado |

---

## 📥 Exemplo de envio no POST /chamados

**Requisição JSON:**

```json
{
  "titulo": "Não consigo acessar o sistema financeiro",
  "descricao": "Aparece erro 403 ao tentar entrar com meu login da empresa."
}
```

O front-end precisa enviar apenas o título e a descrição. As demais informações são preenchidas pelo back-end.

---

## 📤 Exemplo de resposta (201 Created)

```json
{
  "id": 1,
  "titulo": "Não consigo acessar o sistema financeiro",
  "descricao": "Aparece erro 403 ao tentar entrar com meu login da empresa.",
  "status": "ABERTO",
  "categoria": "ACESSO",
  "prioridade": "MEDIA",
  "sugestaoUsuario": "Verifique se sua senha de rede não expirou recentemente e tente acessar em uma aba anônima.",
  "sugestaoSuporte": "Erro 403 indica bloqueio de permissão ou token expirado. O usuário foi orientado a validar expiração de senha e testar em aba anônima. Conferir permissões no AD/IAM.",
  "dataCriacao": "2026-11-29T19:56:16.1968991"
}
```

---

## ⚠️ Observações rápidas
a
- **Banco de dados:** como o banco utilizado é o H2 em memória, todos os chamados cadastrados são apagados quando o servidor é reiniciado.
- **Tempo de resposta:** a chamada `POST /chamados` pode demorar alguns segundos, pois aguarda a análise do Gemini antes de salvar e devolver o ticket.
- **Chave de API:** não compartilhe sua chave do Gemini nem a envie para o GitHub. Utilize variáveis de ambiente para configurá-la.
- **Fallback:** o sistema continua funcionando mesmo sem a chave de API, utilizando os valores padrão `GERAL` / `MEDIA`.

---

Feito por **Samuel Montt** 🚀