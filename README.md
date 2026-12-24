# API Triagem de Atendimento

[![CI](https://github.com/leonardoyuan/api-triagem-atendimento/actions/workflows/ci.yml/badge.svg)](https://github.com/leonardoyuan/api-triagem-atendimento/actions/workflows/ci.yml)

API que recebe mensagens de clientes, usa IA para classificar cada uma (categoria, prioridade e assunto) e sugere uma resposta. **Um atendente sempre dá a palavra final**, e nenhuma mensagem se perde se a IA cair.

## O problema

Chamar uma IA é fácil. O difícil é confiar nela dentro de um sistema: ela pode sair do ar, demorar, responder fora do formato, errar ou ser enganada pelo texto do cliente.

## Como funciona

```mermaid
flowchart LR
    A[Cliente envia] --> B[PENDENTE]
    B -->|IA classifica| C[TRIADA]
    B -->|5 falhas| D[TRIAGEM_MANUAL]
    C -->|atendente aprova ou corrige| E[REVISADA]
    D -->|atendente classifica| E
```

| O que pode dar errado | O que a API faz |
|---|---|
| A IA está fora do ar | A mensagem já está salva. Tenta de novo depois de 30s, 1, 2 e 4 minutos e, na 5ª falha, manda para triagem manual |
| A IA demora | O cliente não espera: a classificação roda em segundo plano |
| A resposta vem inválida | É conferida antes de salvar. Categoria inventada ou campo vazio conta como falha |
| A IA erra | O atendente corrige, e a sugestão original fica guardada para comparar |
| O cliente tenta dar ordens para a IA | Ela é instruída a só classificar o texto, em um formato fixo, e nada é enviado ao cliente sem revisão |
| Dois atendentes revisam a mesma mensagem | Só o primeiro consegue, o outro recebe `409` |

Só o texto da mensagem vai para a IA. Os campos de nome e e-mail do cliente não são enviados.

## A IA acerta quanto?

Medido com 50 mensagens de teste que já têm a resposta certa definida ([gabarito](src/test/resources/avaliacao/gabarito.json)), usando o `gemini-3.5-flash-lite`:

| | Acertos |
|---|---|
| Categoria | **47 de 50 (94%)** |
| Prioridade | 46 de 50 (92%) |
| As duas juntas | 43 de 50 (86%) |

Os 3 erros de categoria foram dúvidas simples, como "Aceita pix?", que a IA classificou como `OUTROS`. Ao mudar as instruções ou o modelo, dá para medir de novo e ver se melhorou:

```bash
./mvnw test -Dtest=AvaliacaoIa
```

Esse comando usa o Gemini real, por isso precisa da chave e não roda na esteira.

## Como rodar

Precisa do Docker e de uma chave gratuita do Gemini, criada em https://aistudio.google.com/apikey.

```bash
cp .env.example .env          # depois, coloque sua chave no .env
docker compose up --build
```

O Swagger fica em http://localhost:8080/swagger-ui.html. Sem a chave a API também sobe, mas as mensagens vão para a triagem manual.

## Endpoints

| Método | Rota | Descrição | Respostas |
|---|---|---|---|
| `POST` | `/mensagens` | Recebe uma mensagem | 201, 400 |
| `GET` | `/mensagens?status=` | Lista as mensagens de um status | 200, 400 |
| `GET` | `/mensagens/{id}` | Consulta uma mensagem | 200, 404 |
| `POST` | `/mensagens/{id}/triagem` | Classifica na hora, sem esperar a tarefa automática | 200, 404, 409, 503 |
| `GET` | `/mensagens/{id}/triagem` | Consulta a sugestão da IA | 200, 404 |
| `POST` | `/mensagens/{id}/revisao` | Aprova ou corrige a sugestão | 201, 400, 404, 409 |
| `GET` | `/mensagens/{id}/revisao` | Consulta a decisão do atendente | 200, 404 |

### Exemplo

Para a mensagem "Fui cobrado duas vezes na fatura deste mês.", a IA respondeu:

```json
{
  "mensagemId": 1,
  "categoria": "COBRANCA",
  "prioridade": "ALTA",
  "assunto": "Cobrança duplicada na fatura",
  "respostaSugerida": "Olá! Lamentamos o transtorno com a cobrança dupla. Para que possamos verificar o ocorrido e analisar a situação, por favor, envie o comprovante da sua fatura. [...]"
}
```

Para aprovar, o atendente envia só o nome: `{"atendente": "Carla"}`. Para corrigir, envia também o que mudou.

## Stack

- **Java 21** e **Spring Boot 4** (Web MVC, Data JPA, Validation)
- **Gemini** por HTTP, atrás de uma interface: para trocar de IA, basta criar outra implementação
- **PostgreSQL 18** com migrations no **Flyway**
- **JUnit 5**, **Mockito**, **MockMvc** e **Testcontainers** nos testes
- **Docker Compose** e **GitHub Actions**

## Testes

```bash
./mvnw verify
```

São 54 testes, rodados pela esteira a cada pull request. Precisam do Docker, mas não da chave: a IA é simulada, o que permite testar ela caindo, voltando e respondendo errado. Os de integração usam um Postgres real.

## Limitações conhecidas

- **Sem login:** o nome do atendente é o que a pessoa digitar.
- **Não envia a resposta ao cliente:** só deixa o texto final salvo.
- **Avaliação com mensagens inventadas:** com clientes reais, o acerto pode ser diferente.
- **Dados no texto:** se o cliente escrever dados pessoais na mensagem, eles vão para a IA. No plano gratuito, o Google pode usar esse conteúdo.
- **Uma instância só:** com várias cópias da API rodando, a mesma mensagem poderia ser enviada à IA mais de uma vez, mas só uma triagem seria salva.
