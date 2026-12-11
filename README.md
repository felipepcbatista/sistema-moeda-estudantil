# Sistema de Moeda Estudantil — PUC Minas | Projeto de Software (2S2026)

**Aplicação no ar:** https://moeda-estudantil-gamma.vercel.app · API: https://moeda-estudantil-api-2vu5.onrender.com/api/instituicoes

Contas de teste: professor `prof.ana` / `prof123` · aluno `maria.silva` / `aluno123` · empresa `cantina.coracao` / `empresa123`. O back-end está no plano gratuito do Render e dorme após 15 min sem uso: o primeiro acesso pode levar até ~2 min (a tela de login avisa).

| Sprint | Entrega | Seções |
|---|---|---|
| **Lab03S01** | Modelagem: casos de uso, histórias de usuário, diagrama de classes e de componentes | 1–7 |
| **Lab03S02** | Modelo ER, estratégia de acesso a dados (ORM + Repository/DAO), CRUDs de aluno e empresa parceira (front-end + back-end) e, adiantado, o fluxo de moedas completo | 8–11 |
| **Lab03S03** | CRUDs na versão final (Spring Security + JWT, cada usuário só acessa os próprios dados), slides da arquitetura, da camada de persistência e tutorial das tecnologias | 12–13 |
| **Lab04S01** | Diagramas de sequência (um por caso de uso + autorização e crédito semestral), Diagrama de Visão Geral da Interação e caso de uso UC11 (Conferir Resgate) incorporado ao modelo | 14 |
| **Lab04S02** | Diagrama de Implantação e aplicação implantada na nuvem (Vercel + Render), com as adaptações que o plano gratuito exigiu | 15 |
| **Lab04S03** | Análise crítica do projeto de outro grupo (Lucas Lafetá Chaves): relatório e três refatorações GRASP enviadas como pull requests | 16 |
| **Lab05S01** | Release 3: escolha de duas funcionalidades (2.3 ciclo de vida dos resgates com State; 2.6 histórico e reversão de operações com Command), justificativa GoF e GRASP, diagramas de estados, de visão geral e de classes da solução | 17 |

## 1. Contexto

Sistema para estimular o reconhecimento do mérito estudantil por meio de uma moeda virtual.
Professores distribuem moedas aos seus alunos; alunos trocam as moedas por vantagens
(produtos e descontos) oferecidas por empresas parceiras.

## 2. Atores

| Ator | Papel |
|---|---|
| **Aluno** | Se cadastra no sistema, consulta extrato, consulta e resgata vantagens com suas moedas. |
| **Professor** | Pré-cadastrado pela instituição. Envia moedas a alunos e consulta o próprio extrato. |
| **Empresa Parceira** | Se cadastra no sistema e cadastra as vantagens que oferece, com custo em moedas. |

Todos os atores autenticam-se com login e senha antes de qualquer operação (exceto o próprio cadastro).

## 3. Regras de negócio extraídas do enunciado

- **RN01** — Cadastro de aluno exige nome, email, CPF, RG, endereço, instituição de ensino e curso.
- **RN02** — Instituições de ensino já estão pré-cadastradas; o aluno apenas seleciona uma delas.
- **RN03** — Professores já estão pré-cadastrados (a instituição envia a lista no momento da parceria), com nome, CPF, departamento e vínculo explícito a uma instituição.
- **RN04** — A cada semestre, cada professor recebe 1.000 moedas. O saldo é acumulável: moedas não distribuídas permanecem e as 1.000 novas são somadas ao saldo corrente. **É um processo de sistema disparado por data (início de semestre), sem ator humano acionando — por isso não aparece como caso de uso no diagrama.**
- **RN05** — Para enviar moedas, o professor precisa ter saldo suficiente, indicar o aluno e informar o motivo do reconhecimento (mensagem aberta, obrigatória).
- **RN06** — Ao receber moedas, o aluno é notificado por email.
- **RN07** — Extrato: o professor vê saldo e envios realizados; o aluno vê saldo, recebimentos e trocas.
- **RN08** — Vantagem cadastrada pela empresa parceira exige nome, descrição, foto do produto e custo em moedas.
- **RN09** — Ao resgatar uma vantagem, o custo é descontado do saldo do aluno (que precisa ter saldo suficiente).
- **RN10** — No resgate, o sistema gera um código único e envia dois emails com esse código: cupom para o aluno (uso na troca presencial) e aviso para a empresa parceira (conferência da troca).
- **RN11** — O **serviço de email** é um sistema externo passivo, apenas acionado pelo sistema. **Não é modelado como ator** no diagrama de casos de uso (não interage buscando um objetivo próprio); aparece no diagrama de componentes como integração (Servidor SMTP).

## 4. Histórias de Usuário

### US01 — Autenticação
**Como** usuário do sistema (Aluno, Professor ou Empresa Parceira),
**quero** informar login e senha,
**para** acessar as funcionalidades correspondentes ao meu perfil.

*Critérios de aceite:*
- Credenciais inválidas impedem o acesso e exibem mensagem de erro.
- Cada perfil só acessa as funcionalidades do próprio papel.
- É pré-condição para todas as demais histórias, exceto US02 e US04 (cadastro).

---

### US02 — Cadastrar-se como aluno
**Como** aluno,
**quero** me cadastrar informando nome, email, CPF, RG, endereço, instituição de ensino e curso,
**para** participar do sistema de mérito.

*Critérios de aceite:*
- Todos os campos da RN01 são obrigatórios.
- A instituição é selecionada de uma lista de instituições pré-cadastradas (RN02).
- CPF e email são únicos no sistema.
- O cadastro define login e senha de acesso.
- O aluno inicia com saldo de 0 moedas.

---

### US03 — Manter cadastro de aluno
**Como** aluno,
**quero** consultar, editar e excluir meu cadastro,
**para** manter meus dados atualizados.

*Critérios de aceite:*
- Edição respeita as mesmas validações do cadastro (US02).
- Um aluno só acessa e altera o próprio cadastro.

---

### US04 — Cadastrar-se como empresa parceira
**Como** empresa parceira,
**quero** me cadastrar no sistema,
**para** oferecer vantagens aos alunos.

*Critérios de aceite:*
- Exige nome, CNPJ e email; CNPJ e email são únicos.
- O cadastro define login e senha de acesso.

---

### US05 — Manter cadastro de empresa parceira
**Como** empresa parceira,
**quero** consultar, editar e excluir meu cadastro,
**para** manter meus dados atualizados.

*Critérios de aceite:*
- Uma empresa só acessa e altera o próprio cadastro.

---

### US06 — Gerenciar vantagens
**Como** empresa parceira,
**quero** cadastrar, editar e desativar as vantagens que ofereço,
**para** que os alunos possam trocá-las por moedas.

*Critérios de aceite:*
- Cadastro exige nome, descrição, foto do produto e custo em moedas (RN08).
- Custo deve ser maior que zero.
- Vantagem desativada deixa de aparecer para os alunos, mas resgates anteriores são preservados no histórico.

---

### US07 — Enviar moedas
**Como** professor,
**quero** enviar moedas a um aluno informando o motivo do reconhecimento,
**para** valorizar bom comportamento, participação em aula etc.

*Critérios de aceite:*
- Bloqueia o envio se o valor for maior que o saldo do professor (RN05).
- O motivo é obrigatório.
- O valor é debitado do professor e creditado ao aluno na mesma operação.
- O aluno recebe email informando valor, professor e motivo (RN06).

---

### US08 — Consultar extrato
**Como** professor ou aluno,
**quero** consultar meu extrato,
**para** ver meu saldo atual e as transações que realizei.

*Critérios de aceite:*
- Exibe saldo atual e transações em ordem cronológica decrescente.
- Professor: créditos semestrais e envios (aluno, valor, motivo, data) (RN07).
- Aluno: recebimentos (professor, valor, motivo, data) e resgates (vantagem, valor, código, data) (RN07).

---

### US09 — Consultar vantagens
**Como** aluno,
**quero** ver as vantagens disponíveis, com descrição, foto, empresa e custo,
**para** escolher em que trocar minhas moedas.

*Critérios de aceite:*
- Lista apenas vantagens ativas.

---

### US10 — Resgatar vantagem
**Como** aluno,
**quero** trocar minhas moedas por uma vantagem,
**para** usufruir do reconhecimento que recebi.

*Critérios de aceite:*
- Bloqueia o resgate se o saldo do aluno for menor que o custo da vantagem (RN09).
- O custo é debitado do saldo do aluno.
- O sistema gera um código único de resgate (RN10).
- O aluno recebe email de cupom com o código; a empresa parceira recebe email com o mesmo código para conferência (RN10).

---

### US11 — Conferir resgate *(incluída na Lab04S01)*
**Como** empresa parceira,
**quero** digitar o código apresentado pelo aluno e ver se ele corresponde a um resgate das minhas vantagens,
**para** realizar a troca presencial com segurança.

*Critérios de aceite:*
- Só aparecem resgates das vantagens da própria empresa.
- Código válido mostra a vantagem, o aluno e a data do resgate; código inexistente mostra "Código não encontrado".
- O código é aceito com ou sem espaços/hífens e em minúsculas.

## 5. Diagrama de Casos de Uso

![Diagrama de Casos de Uso](docs/diagramas/diagrama-caso-de-uso.png)

Fonte PlantUML em [`docs/diagramas/diagrama-caso-de-uso.puml`](docs/diagramas/diagrama-caso-de-uso.puml).

**Notas de escopo:**
- **Crédito semestral de 1.000 moedas** (RN04) não é caso de uso: é processo de sistema disparado por data. No código, vira um job agendado (ver Diagrama de Componentes).
- **Pré-cadastro de instituições e professores** (RN02, RN03) não é caso de uso: o enunciado não define um ator que faça esse cadastro (a lista vem da instituição no momento da parceria). É tratado como carga inicial de dados.
- **Serviço de email** não é ator (RN11).
- **Resgatar Vantagem** inclui **Consultar Vantagens**: o aluno precisa selecionar uma vantagem cadastrada para trocar.
- **Conferir Resgate (UC11)** entrou na Lab04S01: a funcionalidade já existia no código desde a S02 (painel da empresa → *Conferir código*), mas não estava no modelo. Ao desenhar os diagramas de sequência a divergência apareceu, e o modelo foi atualizado para refletir o código.

## 6. Diagrama de Classes

![Diagrama de Classes](docs/diagramas/diagrama-classes.png)

Fonte PlantUML em [`docs/diagramas/diagrama-classes.puml`](docs/diagramas/diagrama-classes.puml).

**Decisões de modelagem:**
- **`Usuario`** é classe abstrata (login, senha, `autenticar()`) da qual `Aluno`, `Professor` e `EmpresaParceira` herdam — reflete o `<<include>>` de Autenticar-se no diagrama de casos de uso.
- **`Conta`** concentra saldo e as operações `creditar()`/`debitar()`/`possuiSaldo()`. Aluno e Professor possuem uma conta cada (composição); a empresa parceira não tem saldo. Isso evita duplicar a lógica de saldo nas duas classes e centraliza a validação de saldo suficiente (RN05, RN09).
- **`Transacao`** é abstrata, com conta de origem e de destino (ambas opcionais), especializada em:
  - `EnvioMoedas` — professor → aluno, com `motivo` obrigatório;
  - `ResgateVantagem` — aluno → (sem destino), ligada à `Vantagem` e com o `codigo` gerado;
  - `CreditoSemestral` — (sem origem) → professor, com o `semestre`.
  O extrato (US08) é a lista de transações em que a conta aparece como origem ou destino.
- **`InstituicaoEnsino`** é associada a `Professor` (*faz parte de*) — atende ao "é necessário deixar explícito que ele faz parte de uma instituição" — e a `Aluno` (*estuda em*).
- **`Endereco`** é objeto de valor embutido no aluno (`<<embeddable>>`), não entidade própria.
- **`curso`** do aluno é `String`: o enunciado não pede curso como entidade com atributos próprios.
- Pacote **`service`** concentra as regras de negócio (camada Model do MVC, ver Seção 7). `TransacaoService` faz envio, resgate, crédito semestral e extrato numa transação atômica (débito + crédito + registro). **`NotificacaoService`** é interface, com implementação por email — permite trocar ou simular o envio de email em teste.

## 7. Diagrama de Componentes

![Diagrama de Componentes](docs/diagramas/diagrama-componentes.png)

Fonte PlantUML em [`docs/diagramas/diagrama-componentes.puml`](docs/diagramas/diagrama-componentes.puml).

**Arquitetura MVC (exigida pelo enunciado):**

| Camada MVC | Componentes |
|---|---|
| **View** | Front-end React (páginas de Aluno, Professor e Empresa Parceira), consumindo a API via cliente HTTP. |
| **Controller** | Controllers REST do Spring Boot — recebem a requisição, validam a entrada e delegam ao service. |
| **Model** | Entidades JPA (diagrama de classes, pacote `model`) + services com as regras de negócio + repositories de acesso a dados. |

**Tecnologias propostas:**

| Item | Tecnologia |
|---|---|
| Back-end | Java 21 + Spring Boot (Web, Validation, Security, Mail) |
| Persistência | Spring Data JPA (Hibernate) + PostgreSQL |
| Autenticação | Spring Security com JWT |
| Email | JavaMailSender via servidor SMTP |
| Crédito semestral | `@Scheduled` do Spring (job agendado) |
| Front-end | React + Vite, Axios |

A estratégia de acesso a dados (ORM via JPA + Repository) e o modelo ER são detalhados na Sprint 2 (Seções 8 e 9).

## 8. Modelo ER (Lab03S02)

![Modelo ER](docs/diagramas/modelo-er.png)

Fonte PlantUML em [`docs/diagramas/modelo-er.puml`](docs/diagramas/modelo-er.puml). A fonte de verdade do schema é a migração [`V1__schema_inicial.sql`](backend/src/main/resources/db/migration/V1__schema_inicial.sql); o diagrama a espelha coluna a coluna.

**Do diagrama de classes para as tabelas:**

| Decisão | Mapeamento | Por quê |
|---|---|---|
| Herança `Usuario` → `Aluno` / `Professor` / `EmpresaParceira` | **JOINED**: tabela `usuario` (login, senha) + uma tabela por subclasse, com PK = FK para `usuario` | Login único entre todos os perfis numa só constraint; subclasses têm colunas bem diferentes, então tabela única teria muitas colunas nulas. |
| Herança `Transacao` → `EnvioMoedas` / `ResgateVantagem` / `CreditoSemestral` | **SINGLE_TABLE**: tabela `transacao` com discriminador `tipo` | Cada subclasse acrescenta um único campo; o extrato (US08) lê tudo de uma conta numa consulta sem joins. |
| `Endereco` (`<<embeddable>>`) | Colunas na própria tabela `aluno` | Objeto de valor, sem identidade própria. |
| Composição Aluno/Professor ↔ `Conta` | FK `conta_id` única em `aluno` e `professor` | Relação 1:1; a conta é criada e excluída junto com o dono (cascade). |
| Regras de integridade no banco | `CHECK saldo >= 0`, `CHECK custo_moedas > 0`, `CHECK valor > 0`, `UNIQUE` em CPF, CNPJ, email, login e código de resgate | Última barreira caso uma regra escape da camada de serviço. |
| CPF, CNPJ e CEP | Gravados só com dígitos | A API aceita com ou sem máscara e normaliza antes de gravar. |

## 9. Estratégia de acesso a dados (Lab03S02)

**Escolha: ORM (JPA/Hibernate) + padrão Repository/DAO via Spring Data JPA, com schema versionado pelo Flyway.**

![Camada de persistência](docs/diagramas/diagrama-persistencia.png)

Fonte PlantUML em [`docs/diagramas/diagrama-persistencia.puml`](docs/diagramas/diagrama-persistencia.puml).

- **ORM (JPA/Hibernate):** as entidades do pacote `model` são as classes do diagrama de classes, anotadas com o mapeamento para as tabelas. Mantém modelo e código alinhados (critério de avaliação).
- **Repository (DAO):** cada agregado tem uma interface em `repository` que estende `JpaRepository`. O Spring gera a implementação; consultas específicas usam nomes de método (`existsByCpf`) ou JPQL (`findExtrato`). Os services dependem só das interfaces, nunca de SQL.
- **Flyway:** o schema é criado por migrações SQL versionadas (`V1` schema, `V2` carga inicial), e o Hibernate roda com `ddl-auto=validate`, só conferindo se as entidades batem com o banco. O banco evolui por versão, e qualquer divergência entre modelo e schema derruba a aplicação na subida, em vez de virar erro silencioso.
- **Carga inicial (V2):** instituições (PUC Minas, UFMG, CEFET-MG) e três professores, cada um já com o crédito de 1.000 moedas do semestre 2026-2 registrado como `CreditoSemestral` (RN02, RN03, RN04).
- **Senhas:** só o hash BCrypt é gravado (`usuario.senha_hash`).

**Alternativas consideradas:** JDBC puro com DAOs escritos à mão (mais código repetitivo e o mapeamento objeto-relacional feito manualmente, sem ganho para este domínio) e `ddl-auto=update` no lugar do Flyway (o schema ficaria implícito e não versionado).

**Mudanças no diagrama de classes nesta sprint:** os métodos `cadastrar`/`atualizar` de `AlunoService` e `EmpresaParceiraService` passaram a receber DTOs de requisição (`AlunoRequest`, `EmpresaParceiraRequest`) em vez da entidade, porque a requisição traz dados que não pertencem à entidade (senha em texto puro, id da instituição). Entrou também o `InstituicaoEnsinoService`, que alimenta a seleção de instituição no cadastro de aluno (RN02).

## 10. CRUDs de aluno e empresa parceira (Lab03S02)

**Fluxo MVC:** tela React → Axios → Controller REST → Service (regras) → Repository → PostgreSQL.

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/instituicoes` | Instituições pré-cadastradas |
| GET | `/api/alunos/{id}` | Consulta aluno |
| POST | `/api/alunos` | Cadastra aluno (US02), saldo inicial 0 |
| PUT | `/api/alunos/{id}` | Edita aluno (US03); senha em branco mantém a atual |
| DELETE | `/api/alunos/{id}` | Exclui aluno; bloqueado se houver movimentação de moedas |
| GET | `/api/empresas/{id}` | Consulta empresa |
| POST | `/api/empresas` | Cadastra empresa (US04) |
| PUT | `/api/empresas/{id}` | Edita empresa (US05) |
| DELETE | `/api/empresas/{id}` | Exclui empresa e suas vantagens; bloqueado se alguma vantagem já foi resgatada |

**Respostas de erro:** `400` com erro por campo (validação), `404` (não encontrado), `422` (regra de negócio: CPF/CNPJ/email/login duplicado, senha ausente no cadastro, exclusão bloqueada). As telas exibem a mensagem geral e o erro embaixo de cada campo.

**Telas (self-service):** o CRUD é feito pelo próprio dono do cadastro, como pedem US03/US05 ("só acessa e altera o próprio cadastro"). *Create* em **Sou aluno** / **Sou empresa**, que já entra no sistema ao final; *Read* e *Update* em **Meu cadastro**; *Delete* em **Meu cadastro → Excluir minha conta**, com confirmação. Não há tela pública listando todos os alunos: ela exporia CPF e endereço de terceiros. Na Sprint 3 as rotas de listagem geral também saíram da API (ver Seção 12).

## 11. Fluxo de moedas (Lab03S02, adiantado)

Implementa as histórias US01 e US06 a US10 em cima do schema que já existia, sem migração nova.

| Etapa | Quem | Tela | Regras |
|---|---|---|---|
| Entrar | Todos | **Entrar** | Confere login e senha (hash BCrypt) e identifica o perfil, que define o menu (US01). |
| Crédito semestral | Sistema | — | Job `@Scheduled` em 1º/fev e 1º/ago, e também na subida da aplicação. Soma 1.000 moedas ao saldo de cada professor e é idempotente por semestre: rodar de novo não credita duas vezes (RN04). |
| Enviar moedas | Professor | **Reconhecer alunos** → botão *Reconhecer* | Exige saldo suficiente, quantidade > 0 e motivo; o aluno precisa ser da instituição do professor. Débito, crédito e registro numa só transação; o aluno recebe email (US07, RN05, RN06). |
| Cadastrar vantagens | Empresa | **Painel** → *Nova vantagem* | Nome, descrição, foto (JPG/PNG/WEBP/GIF, até 5 MB) e custo > 0. Desativar tira a vantagem da vitrine e preserva o histórico de resgates (US06, RN08). |
| Resgatar | Aluno | **Vantagens** | Só vantagens ativas; exige saldo. Gera código único de 8 caracteres e envia dois emails com o mesmo código: cupom ao aluno e aviso à empresa (US09, US10, RN09, RN10). |
| Extrato | Professor e aluno | **Extrato** | Saldo e transações da mais recente para a mais antiga, com sinal do ponto de vista de quem consulta (US08). |
| Conferir troca | Empresa | **Painel** → *Conferir código* | A empresa digita o código apresentado pelo aluno e vê se é válido, de qual vantagem e de qual aluno; lista todos os resgates recebidos (RN10). |

**Painéis por perfil:** cada ator entra num painel próprio. O professor vê saldo, data do próximo crédito, alunos da instituição e reconhecimentos recentes. O aluno vê saldo, reconhecimentos recebidos, a vitrine (com quanto falta para cada vantagem) e os cupons. A empresa vê a conferência de código, as suas vantagens e os resgates recebidos.

**Decisões de implementação:**

- **"Seus alunos" = alunos da mesma instituição.** O enunciado não modela turma; o vínculo explícito do professor é com a instituição (RN03). O envio para aluno de outra instituição é recusado.
- **Concorrência de saldo.** Antes de conferir o saldo, o `TransacaoService` trava as contas envolvidas (`SELECT ... FOR UPDATE`, em ordem de id para evitar deadlock). Sem isso, dois envios simultâneos poderiam ler o mesmo saldo e um sobrescrever o outro. O `CHECK (saldo >= 0)` do banco continua como última barreira.
- **Email só depois do commit.** O `EmailNotificacaoService` monta a mensagem durante a transação e envia no `afterCommit`: nenhum email avisa de uma operação desfeita, e uma falha de SMTP não desfaz a transferência (fica registrada no log).
- **Fotos com nome aleatório** gerado pelo servidor e servidas por `/api/fotos/{arquivo}` (componente "Armazenamento de Fotos" do diagrama de componentes). Até a Lab04S01 ficavam em disco; na Lab04S02 passaram para o banco (Seção 15).
- **Login:** nesta sprint o back-end só conferia a senha; a proteção das rotas com token entrou na Sprint 3 (Seção 12).

**Rotas adicionadas:**

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/auth/login` | Login → `{id, perfil, nome, token}` |
| GET | `/api/professores/{id}` | Professor com saldo |
| GET | `/api/professores/{id}/alunos` | Alunos que o professor pode reconhecer (só nome, curso e saldo) |
| POST | `/api/professores/{id}/envios` | Envia moedas `{alunoId, valor, motivo}` |
| GET | `/api/professores/{id}/extrato` | Extrato do professor |
| GET | `/api/alunos/{id}/extrato` | Extrato do aluno |
| POST | `/api/alunos/{id}/resgates` | Resgata `{vantagemId}` → código do cupom |
| GET | `/api/vantagens` | Vantagens ativas (vitrine) |
| GET | `/api/vantagens/{id}` | Consulta vantagem |
| GET | `/api/empresas/{id}/vantagens` | Vantagens da empresa (ativas e desativadas) |
| POST | `/api/empresas/{id}/vantagens` | Cadastra vantagem (multipart: `dados` JSON + `foto`) |
| PUT | `/api/vantagens/{id}` | Edita vantagem (foto opcional) |
| POST | `/api/vantagens/{id}/desativar` · `/reativar` | Liga/desliga a vantagem na vitrine |
| GET | `/api/fotos/{arquivo}` | Foto da vantagem |
| GET | `/api/empresas/{id}/resgates` | Resgates das vantagens da empresa, com código e aluno |

**Testes automatizados** (`backend/src/test`): 21 testes nesta sprint (28 após a Sprint 3) de integração MockMvc rodando as mesmas migrações Flyway num H2 em modo PostgreSQL, mais testes unitários de `Conta`. Cobrem os CRUDs (cadastro, normalização, validação, duplicidade, edição sem troca de senha, exclusão e bloqueios de exclusão) e o fluxo de moedas: login por perfil, envio com débito/crédito e extratos, saldo insuficiente, motivo obrigatório, aluno de outra instituição, vantagem com foto obrigatória, resgate com código, vantagem desativada, crédito semestral acumulável e idempotente e cálculo do semestre. O fluxo também foi validado de ponta a ponta no PostgreSQL e no Mailpit.

## 12. CRUDs na versão final: segurança (Lab03S03)

Até a Sprint 2, a tela escondia o que cada perfil não devia ver, mas a API aceitava qualquer requisição: quem soubesse montar a chamada conseguia editar o cadastro de outro aluno ou enviar moedas em nome de um professor. Na Sprint 3 a regra passou a valer **na API**.

**Como funciona:**

1. `POST /api/auth/login` confere a senha (BCrypt) e devolve um **token JWT** assinado com HS256 pela própria API (`TokenService`). O token carrega o id do usuário (`sub`), o `perfil` e o `nome`, e vale 8 horas.
2. O front-end guarda o token na sessão e o envia em toda requisição (`Authorization: Bearer ...`). Resposta 401 leva de volta ao login com o aviso "Sua sessão expirou".
3. O Spring Security valida a assinatura e a validade do token em cada requisição (`SegurancaConfig`, OAuth2 Resource Server) e transforma o perfil em papel (`ROLE_ALUNO`, `ROLE_PROFESSOR`, `ROLE_EMPRESA`).
4. Cada rota declara quem pode usá-la com `@PreAuthorize`. As regras de posse ficam no componente `Acesso`: `ehOProprio(id)` (o id da rota é o do usuário logado) e `ehDonoDaVantagem(id)`.

| Rota | Quem pode |
|---|---|
| `POST /api/auth/login`, `POST /api/alunos`, `POST /api/empresas`, `GET /api/instituicoes`, `GET /api/vantagens[/{id}]`, `GET /api/fotos/*` | Qualquer visitante |
| `/api/alunos/{id}` (consulta, edição, exclusão), `/extrato`, `/resgates` | Só o próprio aluno |
| `/api/professores/{id}/**` (alunos, envios, extrato) | Só o próprio professor |
| `/api/empresas/{id}` (consulta, edição, exclusão), `/resgates`, `/vantagens` | Só a própria empresa |
| `PUT /api/vantagens/{id}`, `/desativar`, `/reativar` | Só a empresa dona da vantagem |

Sem token, ou com token inválido ou expirado: **401**. Com token válido acessando o que não é seu: **403**. As duas respostas seguem o formato de erro da API.

**O que mais mudou nos CRUDs:**

- **Trocar a senha exige a senha atual** (`senhaAtual`). A tela de "Meu cadastro" mostra o campo assim que a pessoa digita uma senha nova.
- **Sem listagem geral de alunos nem de empresas na API.** `GET /api/alunos` e `GET /api/empresas` foram removidos: exporiam CPF, endereço e email de terceiros. O cadastro é self-service (cada um lê e altera só o seu).
- **O professor vê só nome, curso e saldo dos alunos** (`AlunoResumoResponse`), sem dados pessoais.

**Decisão e custo (registro):** o JWT é *stateless*: a API não guarda sessões, o que simplifica e escala. O custo é que **um token emitido não pode ser revogado antes de expirar**. Se uma senha for trocada, o token antigo continua valendo até completar as 8 horas. Mitigação adotada: validade curta. Alternativas para um sistema em produção: lista de tokens revogados ou sessão no servidor.

**Testes:** 28 testes automatizados. A suíte `SegurancaTest` usa **tokens reais emitidos pelo login** e cobre: 401 sem token e com token adulterado; aluno barrado no cadastro, no extrato e no resgate de outro aluno; aluno barrado nas rotas de professor; professor barrado de gastar o saldo de outro professor; professor recebendo só o resumo dos alunos; empresa barrada nas vantagens e nos resgates de outra empresa; troca de senha com senha atual errada, ausente e correta. Também foi validado no PostgreSQL real e pela tela (login, token inválido levando ao login, troca de senha).

## 13. Apresentação final (Lab03S03)

Slides da apresentação (arquitetura, camada de persistência e tutorial das tecnologias, 18 slides com notas de fala): https://claude.ai/artifact/5McHAieW5BrBgzzpKYjUZm. O roteiro com a divisão do tempo, o checklist de antes da apresentação e o código-fonte dos slides estão em [`docs/apresentacao/`](docs/apresentacao/).

## 14. Modelo de interação (Lab04S01)

Diagramas de sequência e Diagrama de Visão Geral da Interação, em PlantUML (fontes `.puml` ao lado de cada `.png`). **Foram desenhados a partir do código já implementado**, mensagem a mensagem: cada seta corresponde a uma chamada real de método ou rota HTTP, para manter modelo e código alinhados (critério de avaliação).

### 14.1 Implementação dos casos de uso restantes

Não havia caso de uso pendente: o fluxo de moedas (UC07 a UC10) foi adiantado na Lab03S02 (Seção 11). O que a sprint revelou foi o contrário — uma funcionalidade implementada sem modelo (a conferência de código pela empresa), que virou o **UC11 Conferir Resgate** (Seções 4 e 5).

### 14.2 Diagramas de sequência

| Diagrama | Caso de uso | Fragmentos usados |
|---|---|---|
| [sd00 Autorizar Requisição](docs/diagramas/sequencia/sd00-autorizar-requisicao.png) | Fragmento reutilizado (JWT + `@PreAuthorize` + `Acesso`) | `alt`, `break` |
| [sd01 Autenticar-se](docs/diagramas/sequencia/sd01-autenticar-se.png) | UC01 | `opt`, `alt` |
| [sd02 Cadastrar-se como Aluno](docs/diagramas/sequencia/sd02-cadastrar-aluno.png) | UC02 | `break`, «create», `ref` |
| [sd03 Manter Cadastro de Aluno](docs/diagramas/sequencia/sd03-manter-cadastro-aluno.png) | UC03 | `ref`, `alt`, `opt`, `break`, «destroy» |
| [sd04 Cadastrar-se como Empresa](docs/diagramas/sequencia/sd04-cadastrar-empresa.png) | UC04 | `break`, «create», `ref` |
| [sd05 Manter Cadastro de Empresa](docs/diagramas/sequencia/sd05-manter-cadastro-empresa.png) | UC05 | `ref`, `alt`, `opt`, `break`, «destroy» |
| [sd06 Gerenciar Vantagens](docs/diagramas/sequencia/sd06-gerenciar-vantagens.png) | UC06 | `ref`, `alt`, `opt`, `break`, «create» |
| [sd07 Enviar Moedas](docs/diagramas/sequencia/sd07-enviar-moedas.png) | UC07 | `ref`, `break`, `critical`, `loop`, mensagem assíncrona |
| [sd08 Consultar Extrato](docs/diagramas/sequencia/sd08-consultar-extrato.png) | UC08 | `alt`, `ref`, `loop`, `opt`, multiobjeto |
| [sd09 Consultar Vantagens](docs/diagramas/sequencia/sd09-consultar-vantagens.png) | UC09 | `par`, `ref`, `loop`, `alt` |
| [sd10 Resgatar Vantagem](docs/diagramas/sequencia/sd10-resgatar-vantagem.png) | UC10 (inclui UC09) | `ref`, `break`, `critical`, `loop`, «create», mensagem assíncrona |
| [sd11 Conferir Resgate](docs/diagramas/sequencia/sd11-conferir-resgate.png) | UC11 | `ref`, `par`, `loop`, `opt`, `alt` |
| [sd12 Creditar Semestre](docs/diagramas/sequencia/sd12-creditar-semestre.png) | Processo de sistema (RN04) | `loop`, `opt`, «create», mensagem assíncrona |

**Convenções:** seta cheia = mensagem síncrona; seta aberta = assíncrona; tracejada = retorno; `:Classe` = objeto anônimo; `nome:Classe` = objeto nomeado. Os objetos seguem o MVC: *boundary* = tela React (View), *control* = Controller REST, demais = Model (services, repositories e entidades).

**Decisões de modelagem:**
- **Autorização como `ref`.** A checagem de token e de posse (Seção 12) se repete em toda rota protegida. Em vez de redesenhá-la em cada diagrama, ela está em `sd00` e é referenciada com `ref` — o mesmo uso do operador mostrado em aula para reaproveitar interações.
- **`critical` nas movimentações de moedas.** Em `sd07`, `sd10` e `sd12`, o trecho com `SELECT ... FOR UPDATE`, conferência de saldo, débito/crédito e registro é atômico (`@Transactional` + trava pessimista). É exatamente a semântica de região crítica.
- **`break` para regras de negócio.** Cada `RegraNegocioException` interrompe o fluxo e vira `422`; validação de entrada vira `400`; recurso inexistente `404`. Os diagramas mostram a mensagem que o usuário vê.
- **Email assíncrono depois do commit.** O `EmailNotificacaoService` só registra a mensagem durante a transação; o envio ao SMTP é assíncrono e acontece após o commit (linha divisória "commit da transação"). Por isso nenhum email avisa de uma operação desfeita.
- **`par` onde o código é paralelo.** O painel do aluno e o da empresa carregam dois recursos com `Promise.all`; os dois emails do resgate, ao contrário, são sequenciais e foram desenhados assim.
- **Crédito semestral** não é caso de uso (Seção 5), mas tem diagrama próprio porque é a origem das moedas que circulam no sistema.

### 14.3 Diagrama de Visão Geral da Interação

![Diagrama de Visão Geral da Interação](docs/diagramas/diagrama-visao-geral-interacao.png)

Fonte em [`docs/diagramas/diagrama-visao-geral-interacao.puml`](docs/diagramas/diagrama-visao-geral-interacao.puml). Funciona como o "mapa de capítulos" do sistema: cada nó é um quadro `ref` para um diagrama de sequência da tabela acima, e o fluxo de controle mostra como eles se encadeiam — cadastro ou autenticação, desvio por perfil da sessão e repetição das ações até sair. O crédito semestral roda em paralelo às sessões (`fork`), disparado pelo agendador.

### 14.4 Mudanças nos modelos anteriores

- **Diagrama de casos de uso:** novo UC11 *Conferir Resgate* (Empresa Parceira, `<<include>>` Autenticar-se).
- **Histórias de usuário:** nova US11.
- **Diagrama de classes:** entrou `VantagemService.buscarPorId(id)`, usado pela consulta de vantagem e pela edição/desativação, que existia no código mas faltava no modelo. As demais classes e métodos públicos usados nos diagramas de sequência já estavam modelados.
- Diagrama de componentes: sem mudança.

## 15. Implantação na nuvem (Lab04S02)

| | Endereço |
|---|---|
| **Aplicação (front-end, Vercel)** | https://moeda-estudantil-gamma.vercel.app |
| **API (back-end, Render)** | https://moeda-estudantil-api-2vu5.onrender.com |
| **Banco** | PostgreSQL 16 gerenciado pelo Render (rede interna, sem acesso público) |

### 15.1 Diagrama de Implantação

![Diagrama de Implantação](docs/diagramas/diagrama-implantacao.png)

Fonte em [`docs/diagramas/diagrama-implantacao.puml`](docs/diagramas/diagrama-implantacao.puml).

- **Navegador → Vercel (HTTPS).** A Vercel serve o build do Vite (HTML, JS, CSS) pela rede de borda dela. O [`frontend/vercel.json`](frontend/vercel.json) faz duas coisas: encaminha `/api/*` para o Render e devolve o `index.html` nas demais rotas, porque as rotas do React existem só no navegador. Para o navegador tudo vem do mesmo endereço, então não precisa de CORS.
- **Vercel → Render (HTTPS).** O serviço web roda o jar do Spring Boot num container Docker com JRE 21.
- **Render → PostgreSQL (JDBC, porta 5432, rede interna).** Endereço, porta, banco, usuário e senha chegam por variáveis de ambiente que o [`render.yaml`](render.yaml) liga ao banco gerenciado. O Flyway cria o schema na primeira subida.
- **Render → Mailtrap (HTTPS).** Notificações por email (RN06, RN10) enviadas por API HTTP.
- **Implantação.** O Render cria banco e serviço a partir do `render.yaml` (Blueprint) e compila o `backend/Dockerfile`. O front foi publicado na Vercel enviando o build (`npm run build`) direto pelo painel, sem conectar o GitHub à Vercel.

### 15.2 O que a nuvem exigiu mudar

O plano gratuito do Render tem restrições que quebrariam o sistema da Release 1 ([limites do plano gratuito](https://render.com/docs/free)):

| Restrição | Solução | Onde |
|---|---|---|
| Java não é runtime nativo do Render | `Dockerfile` em dois estágios (Maven → JRE 21 Alpine), JVM ajustada a 512 MB e 0,1 CPU, usuário sem privilégios | `backend/Dockerfile` |
| O disco é apagado a cada reinício ou deploy: as fotos das vantagens sumiriam | Fotos gravadas no PostgreSQL (migração `V3__fotos_no_banco.sql`, entidade `Foto`, `FotoRepository`). A interface do `FotoStorage` não mudou. Como cada foto tem nome único e nunca muda, a resposta leva cache de 1 ano | `FotoStorage`, `FotoController` |
| Saída por SMTP (portas 25, 465, 587) bloqueada | Interface `CanalEmail` com duas implementações escolhidas por configuração (`app.mail.provedor`): `SmtpCanalEmail` (local, Mailpit) e `MailtrapCanalEmail` (nuvem, API HTTP). O email continua saindo só depois do commit e uma falha de envio só vai para o log | `service/` |
| Endereço do banco e segredos mudam por ambiente | Tudo por variável de ambiente; o Render gera o segredo do JWT | `application.properties`, `render.yaml` |
| O serviço dorme após 15 min sem uso | A tela de login avisa quando a resposta passa de 5 s | `Login.jsx` |

**Por que Mailtrap:** os emails da demonstração são fictícios (`@aluno.exemplo.com`). O Sandbox do Mailtrap captura as mensagens numa caixa de testes, como o Mailpit faz localmente; um provedor de envio real devolveria tudo.

**Mudanças nos modelos:** diagramas de classes (`Foto`, `CanalEmail` e implementações), de componentes (serviço de email), de persistência (`FotoRepository`, migração V3) e modelo ER (tabela `foto`).

### 15.3 Validação

- **30 testes automatizados** (`mvn test`), dois novos: a chamada HTTP ao Mailtrap e a gravação da foto no banco, byte a byte.
- **Imagem Docker com os limites do plano gratuito** (`--memory=512m --cpus=0.1`) contra um PostgreSQL limpo: aplicação no ar em 99 s, usando 218 MB de 512 MB. Depois de popular os dados e **reiniciar o container**, as fotos continuaram sendo servidas, idênticas.
- **Na nuvem**, pelo endereço da Vercel: página inicial, rotas internas, vitrine com fotos, login dos três perfis, extrato do aluno e bloqueio sem token (401).

### 15.4 Limites conhecidos do plano gratuito

- **Primeiro acesso lento:** o serviço dorme após 15 min sem tráfego e leva ~1–2 min para voltar.
- **Banco com prazo:** o PostgreSQL gratuito do Render expira 30 dias após a criação (criado em 27/11/2026). Para recriar: novo Blueprint a partir do `render.yaml`; o Flyway refaz o schema e `scripts/popular-demo.mjs` repovoa os dados.
- **Emails:** para ativar, criar uma caixa no Mailtrap Sandbox e definir `MAILTRAP_URL` (`https://sandbox.api.mailtrap.io/api/send/{inbox_id}`) e `MAILTRAP_TOKEN` em *moeda-estudantil-api → Environment*. Sem isso, o sistema funciona e as falhas de envio ficam só no log.

### 15.5 Como implantar

1. **Render:** *New → Blueprint →* URL do repositório. O `render.yaml` cria o banco e o serviço; informar `MAILTRAP_URL` e `MAILTRAP_TOKEN`.
2. **Vercel:** ajustar o destino de `/api/*` em `frontend/vercel.json` para o endereço do serviço no Render, rodar `npm run build` em `frontend/` e publicar a pasta gerada junto com o `vercel.json`. Também funciona importando o repositório com *Root Directory* `frontend`.
3. **Dados de demonstração:** `API_URL=https://<servico>.onrender.com/api node scripts/popular-demo.mjs`.

## 16. Análise crítica de outro projeto (Lab04S03)

Projeto analisado: [lucaslmchaves/sistema-moeda-estudantil](https://github.com/lucaslmchaves/sistema-moeda-estudantil) (commit `6bc8aac`), com aplicação em https://sistema-moeda-estudantil-gold.vercel.app.

**Relatório:** [`docs/entregas/Lab04S03-analise-critica.pdf`](docs/entregas/Lab04S03-analise-critica.pdf). Cobre arquitetura e tecnologias, organização do GitHub, configuração do ambiente seguindo o README (executada no Windows, com tempos e erros), erros nos diagramas e desalinhamentos entre o projeto e a implementação.

**Refatorações GRASP**, uma por pull request, sem mudar o comportamento da API. Os 231 testes do projeto continuam passando em cada uma, e cada PR traz testes novos:

| PR | Padrão | Mudança |
|---|---|---|
| [#22](https://github.com/lucaslmchaves/sistema-moeda-estudantil/pull/22) | Criador + Especialista na Informação | `Professor.enviar_moedas` cria o `EnvioMoedas` e movimenta as contas, no lugar do serviço |
| [#23](https://github.com/lucaslmchaves/sistema-moeda-estudantil/pull/23) | Especialista na Informação | `Vantagem.pertence_a` e `Vantagem.excluir`; a exclusão lógica sai do repositório |
| [#24](https://github.com/lucaslmchaves/sistema-moeda-estudantil/pull/24) | Polimorfismo | Cada `Transacao` responde `valor_para`/`descricao_para`; sai a cadeia de `isinstance` do controller |

## 17. Release 3 — projeto das funcionalidades (Lab05S01)

**Documento:** [`docs/entregas/Lab05S01-projeto-funcionalidades.pdf`](docs/entregas/Lab05S01-projeto-funcionalidades.pdf). Diagramas em [`docs/lab05/`](docs/lab05/) (fonte PlantUML, PNG e SVG).

| Funcionalidade | Padrão GoF | Padrões GRASP | Objeto do diagrama de estados |
|---|---|---|---|
| 2.3 Controle do ciclo de vida dos resgates | State | Especialista, Polimorfismo, Variações Protegidas, Indireção, Controlador, Invenção Pura | `ResgateVantagem`: Solicitado → Aguardando utilização → Confirmado / Cancelado / Expirado |
| 2.6 Histórico e reversão de operações | Command | Indireção, Invenção Pura, Polimorfismo, Criador, Especialista, Variações Protegidas, Controlador | `Operacao`: Registrada → Pendente de efetivação → Efetivada / Cancelada / Recusada / Estornada |

As duas se ligam: cancelar ou expirar um resgate gera a devolução das moedas como operação compensatória no histórico, e a confirmação do uso pela empresa efetiva a operação de resgate. Nada é apagado: cancelamento e estorno criam lançamentos novos que apontam para a operação original.

| Diagrama | Arquivo |
|---|---|
| Estados do resgate | [estados-resgate.png](docs/lab05/estados-resgate.png) |
| Visão geral do ciclo de vida do resgate | [visao-geral-resgate.png](docs/lab05/visao-geral-resgate.png) |
| Estados da operação | [estados-operacao.png](docs/lab05/estados-operacao.png) |
| Visão geral do histórico e reversão | [visao-geral-operacoes.png](docs/lab05/visao-geral-operacoes.png) |
| Classes da solução (integração com a Release 2) | [classes-solucao.png](docs/lab05/classes-solucao.png) |

## 18. Como executar

Pré-requisitos: Java 21, Maven, Node 20+ e Docker.

```bash
# 1. Banco (PostgreSQL 16 na porta 5434) e servidor de email de teste (Mailpit)
docker compose up -d

# 2. Back-end (http://localhost:8080); o Flyway cria o schema e a carga inicial na primeira subida
cd backend
mvn spring-boot:run

# 3. Front-end (http://localhost:5180); o Vite encaminha /api para o back-end
cd frontend
npm install
npm run dev

# 4. (opcional) Dados de demonstração, com o back-end rodando e o banco recém-criado
node scripts/popular-demo.mjs
```

O script `scripts/popular-demo.mjs` cria, pela própria API e passando pelas mesmas regras de negócio, 5 alunos, 5 empresas parceiras, 7 vantagens com foto, 7 reconhecimentos e 2 resgates. Para recomeçar do zero: `docker compose down -v`, `docker compose up -d`, reinicie o back-end e rode o script de novo.

Testes do back-end: `cd backend && mvn test` (30 testes; não precisam do Docker).

**Segredo do JWT:** em desenvolvimento há um valor padrão em `application.properties`. Fora do ambiente local, defina a variável de ambiente `JWT_SEGREDO` (mínimo de 32 caracteres).

**Emails enviados pelo sistema:** caixa de entrada do Mailpit em http://localhost:8025.

**Contas:**

| Perfil | Login | Senha | Origem |
|---|---|---|---|
| Professor | `prof.ana`, `prof.bruno` (PUC Minas), `prof.carla` (UFMG) | `prof123` | carga inicial (V2) |
| Aluno | `maria.silva`, `joao.pereira`, `beatriz.costa`, `lucas.almeida` (PUC Minas), `pedro.santos` (UFMG) | `aluno123` | script de demonstração |
| Empresa | `cantina.coracao`, `livraria.paginaviva`, `papelaria.pontovirgula`, `horizonte.idiomas`, `academia.movimento` | `empresa123` | script de demonstração |

A tela **Entrar** tem atalhos que preenchem uma conta de cada perfil.

**Roteiro de demonstração (≈5 min):**
1. Entre como `prof.ana` → **Reconhecer** um aluno: escolha a quantidade, um motivo e envie. O saldo cai no cabeçalho.
2. Abra http://localhost:8025: o aluno recebeu o email com o motivo.
3. Entre como `maria.silva` → o reconhecimento aparece no painel → **Resgatar** uma vantagem → confirme. O código do cupom aparece na tela e chega por email.
4. Entre como a empresa da vantagem → **Conferir código** com o código do cupom: aparece "Código válido", com vantagem e aluno.
5. Mostre o **Extrato** do professor e do aluno e, na empresa, *Nova vantagem* com a prévia de como o aluno verá.
6. CRUD: **Sou aluno** (cadastro), **Meu cadastro** (consulta, edição e exclusão da própria conta).
