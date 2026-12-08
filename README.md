# 🎓 Sistema de Matrículas

> Sistema web para informatizar as matrículas de uma universidade: a secretaria gera o currículo de cada semestre e abre o período de matrículas, os alunos se matriculam (e cancelam) em disciplinas, os professores consultam seus alunos e o sistema de cobranças é notificado a cada alteração.

---

## 🚧 Status do Projeto

![Status](https://img.shields.io/badge/status-protótipo-yellow?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-25-007396?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![React](https://img.shields.io/badge/React-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)
![Vite](https://img.shields.io/badge/Vite-646CFF?style=for-the-badge&logo=vite&logoColor=white)
![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?style=for-the-badge&logo=typescript&logoColor=white)
![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-06B6D4?style=for-the-badge&logo=tailwindcss&logoColor=white)
![MongoDB Atlas](https://img.shields.io/badge/MongoDB_Atlas-47A248?style=for-the-badge&logo=mongodb&logoColor=white)

---

## 📚 Índice

- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Histórias de Usuário](#-histórias-de-usuário)
- [Modelagem UML](#-modelagem-uml)
- [Regras de Negócio](#-regras-de-negócio)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
- [Instalação e Execução](#-instalação-e-execução)
- [Endpoints da API](#-endpoints-da-api)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
- [Evolução dos Modelos](#-evolução-dos-modelos)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Licença](#-licença)

---

## 📝 Sobre o Projeto

Uma universidade pretende informatizar seu sistema de matrículas. A **secretaria** gera o currículo de cada semestre e mantém as informações sobre disciplinas, professores e alunos. Cada **curso** tem um nome, um número de créditos e é constituído por diversas disciplinas.

Durante o **período de matrículas**, o **aluno** acessa o sistema para se matricular em até **4 disciplinas obrigatórias (1ª opção)** e **2 optativas**, ou para cancelar matrículas feitas anteriormente. Cada disciplina aceita no máximo **60 alunos**; ao final do período, só ficam **ativas** as que tiverem pelo menos **3 inscritos**, e as demais são **canceladas**. A cada inscrição, o **sistema de cobranças** é notificado para que o aluno seja cobrado pelas disciplinas do semestre. Os **professores** consultam os alunos matriculados em cada disciplina. Todos os usuários fazem **login com usuário e senha**.

Projeto desenvolvido no laboratório de *Desenvolvimento e Integração de Aplicações Web* com Spring Boot (back-end), React + Vite (front-end) e MongoDB Atlas (banco de dados).

---

## ✨ Funcionalidades Principais

- 🔐 **Autenticação obrigatória** para alunos, professores e secretaria (senha com hash BCrypt, token de sessão).
- 🧭 **Menus e rotas por perfil** (aluno, professor, secretaria) no front-end e autorização por perfil no back-end.
- 🏫 **Secretaria**: cadastro de cursos, disciplinas, professores e alunos; geração do currículo do semestre; abertura e encerramento do período de matrículas.
- 📝 **Aluno**: matrícula em disciplinas obrigatórias/optativas, cancelamento, histórico de matrículas e consulta de cobranças.
- 👩‍🏫 **Professor**: lista de disciplinas por semestre e alunos matriculados em cada uma.
- 💳 **Integração com o sistema de cobranças** (simulada) notificada a cada matrícula, cancelamento e encerramento de período.
- 🌱 **Carga inicial** de dados de exemplo para demonstração.

---

## 📋 Histórias de Usuário

### Autenticação

**US01 – Login**
Como **usuário do sistema** (aluno, professor ou secretaria), quero **entrar com meu usuário e senha** para **acessar apenas as funcionalidades do meu perfil**.
- [x] Usuário ou senha inválidos exibem a mensagem "Usuário ou senha inválidos".
- [x] Após o login, cada perfil é levado à sua página inicial.
- [x] Nenhuma rota da API (exceto o login) funciona sem token válido.
- [x] As senhas são armazenadas com hash (nunca em texto puro).

**US02 – Logout**
Como **usuário**, quero **sair do sistema** para **que ninguém use minha sessão**.
- [x] O token é invalidado no servidor e removido do navegador.

### Secretaria

**US03 – Manter cursos**
Como **secretaria**, quero **cadastrar, editar e excluir cursos (nome e créditos)** para **organizar as disciplinas da universidade**.
- [x] Não é possível excluir curso que possua disciplinas ou alunos.

**US04 – Manter disciplinas**
Como **secretaria**, quero **cadastrar disciplinas com código, nome, créditos, valor, curso e professor** para **ofertá-las nos currículos**.
- [x] O código da disciplina é único.
- [x] A disciplina passa a fazer parte do curso escolhido.
- [x] Não é possível excluir disciplina que já teve matrículas ou que está em um currículo.

**US05 – Manter professores**
Como **secretaria**, quero **cadastrar professores com login e senha** para **que eles possam acessar o sistema**.
- [x] O login é único entre todos os usuários.
- [x] Na edição, senha em branco mantém a senha atual.

**US06 – Manter alunos**
Como **secretaria**, quero **cadastrar alunos com nº de matrícula, curso, login e senha** para **que eles possam se matricular**.
- [x] O nº de matrícula e o login são únicos.

**US07 – Gerar currículo do semestre**
Como **secretaria**, quero **gerar o currículo de um semestre escolhendo as disciplinas ofertadas e as datas do período de matrículas** para **definir o que os alunos poderão cursar**.
- [x] Só existe um currículo por semestre.
- [x] O currículo pode ser editado/excluído enquanto o período não foi aberto.

**US08 – Abrir período de matrículas**
Como **secretaria**, quero **abrir o período de matrículas de um currículo** para **liberar as inscrições dos alunos**.
- [x] Só pode haver um período aberto por vez.
- [x] As disciplinas do currículo passam a aceitar inscrições.

**US09 – Encerrar período de matrículas**
Como **secretaria**, quero **encerrar o período de matrículas** para **definir quais disciplinas vão ocorrer no semestre**.
- [x] Disciplinas com 3 ou mais alunos ficam **ativas**; com menos de 3, ficam **canceladas**.
- [x] Matrículas em disciplinas canceladas são marcadas como "disciplina cancelada" e a cobrança do aluno é recalculada.
- [x] O sistema exibe o resumo de disciplinas ativas e canceladas.

### Aluno

**US10 – Matricular-se em disciplinas**
Como **aluno**, quero **me matricular nas disciplinas do currículo vigente, indicando se é obrigatória ou optativa**, para **cursá-las no próximo semestre**.
- [x] Só é possível durante o período de matrículas (aberto e dentro das datas).
- [x] Máximo de **4 obrigatórias** e **2 optativas** por semestre.
- [x] Não é possível se matricular duas vezes na mesma disciplina.
- [x] Disciplina com 60 inscritos tem as inscrições encerradas.
- [x] Após a matrícula, o sistema de cobranças é notificado.

**US11 – Cancelar matrícula**
Como **aluno**, quero **cancelar uma matrícula feita anteriormente** para **ajustar minha grade**.
- [x] Só é possível durante o período de matrículas.
- [x] Se a disciplina estava lotada, ela volta a aceitar inscrições.
- [x] O sistema de cobranças é notificado.

**US12 – Consultar matrículas e cobranças**
Como **aluno**, quero **ver meu histórico de matrículas e o valor cobrado por semestre** para **acompanhar minha situação**.

### Professor

**US13 – Consultar alunos matriculados**
Como **professor**, quero **ver os alunos matriculados em cada uma das minhas disciplinas** para **me preparar para o semestre**.
- [x] O professor só vê as próprias disciplinas.
- [x] É possível escolher o semestre (currículo).

---

## 📐 Modelagem UML

Os fontes dos diagramas estão em [`docs/diagramas`](docs/diagramas) no formato **PlantUML** (`.puml`). Para gerar as imagens, use a extensão *PlantUML* do VS Code/IntelliJ ou o site [plantuml.com](https://www.plantuml.com/plantuml). Abaixo, as versões em Mermaid, renderizadas direto pelo GitHub.

| Diagrama | Fonte |
|---|---|
| Casos de Uso | [`caso-de-uso.puml`](docs/diagramas/caso-de-uso.puml) |
| Classes | [`classes.puml`](docs/diagramas/classes.puml) |
| Arquitetura (componentes) | [`arquitetura.puml`](docs/diagramas/arquitetura.puml) |
| Sequência – matrícula | [`sequencia-matricula.puml`](docs/diagramas/sequencia-matricula.puml) |

### Diagrama de Casos de Uso

```mermaid
flowchart LR
    usuario(["👤 Usuário"])
    aluno(["🎓 Aluno"])
    professor(["👩‍🏫 Professor"])
    secretaria(["🏫 Secretaria"])
    cobranca(["💳 Sistema de Cobranças"])

    subgraph sistema["Sistema de Matrículas"]
        uc01(["UC01 Efetuar login"])
        uc02(["UC02 Efetuar logout"])
        uc03(["UC03 Matricular-se em disciplina"])
        uc04(["UC04 Cancelar matrícula"])
        uc05(["UC05 Consultar minhas matrículas"])
        uc06(["UC06 Consultar cobranças"])
        uc07(["Notificar sistema de cobranças"])
        uc08(["UC08 Consultar alunos por disciplina"])
        uc09(["UC09 Manter alunos"])
        uc10(["UC10 Manter professores"])
        uc11(["UC11 Manter cursos"])
        uc12(["UC12 Manter disciplinas"])
        uc13(["UC13 Gerar currículo do semestre"])
        uc14(["UC14 Abrir período de matrículas"])
        uc15(["UC15 Encerrar período de matrículas"])
    end

    aluno -. herda .-> usuario
    professor -. herda .-> usuario
    secretaria -. herda .-> usuario

    usuario --- uc01 & uc02
    aluno --- uc03 & uc04 & uc05 & uc06
    professor --- uc08
    secretaria --- uc09 & uc10 & uc11 & uc12 & uc13 & uc14 & uc15

    uc03 -. include .-> uc07
    uc04 -. include .-> uc07
    uc15 -. include .-> uc07
    uc07 --- cobranca
```

### Diagrama de Classes

```mermaid
classDiagram
    direction TB

    class Usuario {
        <<abstract>>
        -String id
        -String nome
        -String email
        -String login
        -String senha
        +getPerfil()* Perfil
    }
    class Aluno {
        -String matricula
        -String cursoId
    }
    class Professor {
        -String departamento
    }
    class Secretario
    class Perfil {
        <<enumeration>>
        ALUNO
        PROFESSOR
        SECRETARIA
    }

    class Curso {
        -String id
        -String nome
        -int creditos
        -List~String~ disciplinaIds
        +adicionarDisciplina(String id)
        +removerDisciplina(String id)
    }

    class Disciplina {
        +int MIN_ALUNOS$
        +int MAX_ALUNOS$
        -String id
        -String codigo
        -String nome
        -int creditos
        -double valor
        -String cursoId
        -String professorId
        -StatusDisciplina status
        +aceitaInscricoes() boolean
        +atualizarLotacao(long inscritos)
        +encerrarPeriodo(long inscritos)
        +reabrirInscricoes()
    }
    class StatusDisciplina {
        <<enumeration>>
        ABERTA
        LOTADA
        ATIVA
        CANCELADA
    }

    class Curriculo {
        -String id
        -String semestre
        -List~String~ disciplinaIds
        -PeriodoMatricula periodoMatricula
        +ofertaDisciplina(String id) boolean
    }
    class PeriodoMatricula {
        -LocalDate dataInicio
        -LocalDate dataFim
        -StatusPeriodo status
        +estaAberto(LocalDate hoje) boolean
        +abrir()
        +encerrar()
    }
    class StatusPeriodo {
        <<enumeration>>
        PLANEJADO
        ABERTO
        ENCERRADO
    }

    class Matricula {
        +int MAX_OBRIGATORIAS$
        +int MAX_OPTATIVAS$
        -String id
        -String alunoId
        -String disciplinaId
        -String curriculoId
        -String semestre
        -TipoMatricula tipo
        -StatusMatricula status
        -LocalDateTime dataMatricula
        -LocalDateTime dataCancelamento
        +cancelar()
        +marcarDisciplinaCancelada()
        +estaAtiva() boolean
    }
    class TipoMatricula {
        <<enumeration>>
        OBRIGATORIA
        OPTATIVA
    }
    class StatusMatricula {
        <<enumeration>>
        ATIVA
        CANCELADA
        DISCIPLINA_CANCELADA
    }

    class Cobranca {
        -String id
        -String alunoId
        -String semestre
        -List~ItemCobranca~ itens
        -double valorTotal
        -LocalDateTime atualizadaEm
        +substituirItens(List~ItemCobranca~ itens)
    }
    class ItemCobranca {
        <<record>>
        String disciplinaId
        String codigo
        String nome
        double valor
    }

    class SessaoToken {
        -String id
        -String token
        -String usuarioId
        -Perfil perfil
        -Instant expiraEm
        +expirado() boolean
    }

    class SistemaCobranca {
        <<interface>>
        +notificarMatricula(String alunoId, String curriculoId)
    }
    class SistemaCobrancaService

    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretario
    Usuario ..> Perfil

    Curso "1" o-- "1..*" Disciplina : constituído por
    Aluno "*" --> "1" Curso : cursa
    Professor "1" -- "*" Disciplina : leciona
    Disciplina --> StatusDisciplina

    Curriculo "1" *-- "1" PeriodoMatricula
    Curriculo "*" o-- "1..*" Disciplina : oferta
    PeriodoMatricula --> StatusPeriodo

    Aluno "1" -- "*" Matricula : realiza
    Matricula "*" --> "1" Disciplina
    Matricula "*" --> "1" Curriculo
    Matricula --> TipoMatricula
    Matricula --> StatusMatricula

    Aluno "1" -- "*" Cobranca : é cobrado
    Cobranca "1" *-- "*" ItemCobranca
    SessaoToken "*" --> "1" Usuario

    SistemaCobranca <|.. SistemaCobrancaService
    SistemaCobrancaService ..> Cobranca : grava
```

### Diagrama de Arquitetura

```mermaid
flowchart TB
    user(["👤 Aluno / Professor / Secretaria"])

    subgraph fe["Front-end — React + Vite + TypeScript + Tailwind"]
        pages["pages (Login, Aluno, Professor, Secretaria)"]
        auth["auth (AuthProvider / useAuth)"]
        apiclient["api (client.ts + services.ts)"]
        pages --> auth --> apiclient
        pages --> apiclient
    end

    subgraph be["Back-end — Spring Boot 4 / Java 25"]
        sec["security<br/>SecurityConfig + TokenAuthenticationFilter"]
        ctrl["controller<br/>REST /api/**"]
        svc["service<br/>regras de negócio"]
        cob["SistemaCobranca<br/>(interface) ← SistemaCobrancaService"]
        repo["repository<br/>Spring Data MongoDB"]
        model["model<br/>documentos de domínio"]
        sec --> ctrl --> svc --> repo --> model
        svc --> cob --> repo
    end

    db[("MongoDB Atlas<br/>sistema_matriculas")]

    user --> pages
    apiclient -- "HTTP/JSON<br/>Authorization: Bearer token" --> sec
    repo -- "mongodb+srv://" --> db
```

---

## 📏 Regras de Negócio

| # | Regra | Onde está implementada |
|---|---|---|
| RN01 | Login obrigatório; senha validada com hash BCrypt | `AutenticacaoService.login`, `SecurityConfig` |
| RN02 | Matrícula e cancelamento só durante o período de matrículas (aberto e dentro das datas) | `PeriodoMatricula.estaAberto`, `MatriculaService` |
| RN03 | Até 4 disciplinas obrigatórias (1ª opção) e 2 optativas por semestre | `Matricula.MAX_OBRIGATORIAS / MAX_OPTATIVAS`, `MatriculaService.matricular` |
| RN04 | Máximo de 60 alunos por disciplina; ao atingir, inscrições encerradas | `Disciplina.atualizarLotacao` |
| RN05 | Ao fim do período, disciplina com ≥ 3 alunos fica ativa; senão é cancelada | `Disciplina.encerrarPeriodo`, `CurriculoService.encerrarPeriodo` |
| RN06 | Sistema de cobranças é notificado após matrícula, cancelamento e encerramento | `SistemaCobranca.notificarMatricula` |
| RN07 | Professor só vê alunos das próprias disciplinas | `DisciplinaService.listarAlunosMatriculados` |
| RN08 | Apenas um período de matrículas aberto por vez; um currículo por semestre | `CurriculoService` |
| RN09 | Login único entre todos os usuários | `UsuarioService.garantirLoginDisponivel` |

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end

- **Framework:** React
- **Linguagem:** TypeScript
- **Estilização:** Tailwind CSS (via `@tailwindcss/vite`, sem CSS próprio)
- **Roteamento:** React Router
- **Estado de autenticação:** Context API
- **Build Tool:** Vite

### 🖥️ Back-end

- **Linguagem:** Java 25
- **Framework:** Spring Boot 4.2.0 (Spring Web MVC, Spring Security, Bean Validation)
- **Banco de Dados:** MongoDB Atlas
- **Acesso a dados:** Spring Data MongoDB
- **Autenticação:** login com usuário/senha (BCrypt) + token de sessão opaco (Bearer)
- **Build e dependências:** Apache Maven

---

## 🏗 Arquitetura

O sistema segue uma **arquitetura cliente-servidor em camadas**:

- **Front-end (SPA)**: React consome a API REST. O `AuthProvider` guarda o usuário logado; o token fica no `localStorage` e é enviado no cabeçalho `Authorization: Bearer <token>`. As rotas são protegidas por perfil (`ProtectedRoute`).
- **Back-end (API REST)**, organizado em pacotes:
  - `controller` – recebe as requisições HTTP e aplica autorização por perfil com `@PreAuthorize`;
  - `service` – concentra as regras de negócio (matrícula, período, cobrança…);
  - `repository` – interfaces Spring Data MongoDB;
  - `model` – documentos do domínio (as regras simples ficam nas próprias entidades, ex.: `Disciplina.atualizarLotacao`);
  - `dto` – records de entrada/saída da API (a API não expõe entidades, e a senha nunca sai do servidor);
  - `security` – filtro de token, configuração de CORS e de rotas públicas;
  - `exception` – tratamento global de erros no formato *Problem Details* (RFC 9457).
- **Banco de dados**: MongoDB Atlas, com uma coleção por agregado (`alunos`, `professores`, `secretarios`, `cursos`, `disciplinas`, `curriculos`, `matriculas`, `cobrancas`, `sessoes`). As referências entre documentos são feitas por id.

**Decisões de projeto**

- **Sistema de cobranças como interface (`SistemaCobranca`)**: a especificação trata a cobrança como um sistema externo. A implementação atual (`SistemaCobrancaService`) grava a cobrança no MongoDB; trocar por uma integração real (REST, fila) exige apenas uma nova implementação.
- **Currículo com período embutido**: cada semestre tem um `Curriculo` com as disciplinas ofertadas e o seu `PeriodoMatricula`. As matrículas apontam para o currículo, o que permite contar inscritos por semestre.
- **Token de sessão no banco (coleção `sessoes`)** em vez de JWT: simples, sem dependências extras e permite logout real (o token é apagado).

---

## 🔧 Instalação e Execução

### Pré-requisitos

- **JDK 25**
- **Maven 3.9+** (ou o `mvnw` gerado pelo Spring Initializr)
- **Node.js** (versão LTS) e **npm**
- Conta gratuita no **MongoDB Atlas**

### 🍃 Configurando o MongoDB Atlas

1. Crie uma conta em [mongodb.com/cloud/atlas](https://www.mongodb.com/cloud/atlas/register) e um **cluster gratuito (M0)**.
2. Em **Database Access**, crie um usuário de banco (ex.: `matriculas_app`) com senha e permissão **Read and write to any database**.
3. Em **Network Access**, adicione o seu IP (**Add Current IP Address**). Para testes, pode liberar `0.0.0.0/0`.
4. No cluster, clique em **Connect → Drivers → Java** e copie a *connection string*:
   ```
   mongodb+srv://matriculas_app:<senha>@cluster0.xxxxx.mongodb.net/?retryWrites=true&w=majority&appName=Cluster0
   ```
5. Não é preciso criar o banco nem as coleções: o banco `sistema_matriculas` e as coleções são criados automaticamente na primeira execução.

> ⚠️ Se a senha tiver caracteres especiais (`@`, `:`, `/`, `#`…), codifique-os na URL (ex.: `@` → `%40`).

### Variáveis de Ambiente

#### Back-end

| Variável | Descrição | Padrão |
|---|---|---|
| `MONGODB_URI` | Connection string do MongoDB Atlas | `mongodb://localhost:27017` |
| `MONGODB_DATABASE` | Nome do banco | `sistema_matriculas` |
| `FRONTEND_URL` | Origem liberada no CORS | `http://localhost:5173` |
| `ADMIN_LOGIN` / `ADMIN_SENHA` | Usuário inicial da secretaria | `admin` / `admin123` |
| `SEED_EXEMPLO` | Cria dados de exemplo na 1ª execução | `true` |

#### Front-end

| Variável | Descrição | Padrão |
|---|---|---|
| `VITE_API_URL` | URL da API | `http://localhost:8080` |

### Executando o back-end

```bash
cd backend

# Linux / macOS
export MONGODB_URI="mongodb+srv://matriculas_app:SENHA@cluster0.xxxxx.mongodb.net/?retryWrites=true&w=majority"
./mvnw spring-boot:run

# Windows (PowerShell)
$env:MONGODB_URI="mongodb+srv://matriculas_app:SENHA@cluster0.xxxxx.mongodb.net/?retryWrites=true&w=majority"
.\mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`. No log deve aparecer `Usuário da secretaria criado` e `Dados de exemplo criados` na primeira execução.

### Executando o front-end

```bash
cd frontend
npm install
npm run dev
```

Acesse `http://localhost:5173`.

### 👤 Usuários de teste (criados automaticamente)

| Perfil | Login | Senha |
|---|---|---|
| Secretaria | `admin` | `admin123` |
| Professor | `prof.ana` / `prof.carlos` | `prof123` |
| Aluno | `aluno1` … `aluno4` | `aluno123` |

Os dados de exemplo incluem o curso *Engenharia de Software*, 8 disciplinas e um currículo com o período de matrículas **já aberto** (de ontem até daqui a 30 dias).

### Roteiro de demonstração

1. Entre como `aluno1`, matricule-se em 4 obrigatórias e 2 optativas e veja a cobrança gerada. Tente uma 5ª obrigatória (bloqueada).
2. Repita com `aluno2` e `aluno3` em algumas das mesmas disciplinas.
3. Entre como `prof.ana` e veja os alunos de cada disciplina.
4. Entre como `admin`, encerre o período e veja quais disciplinas ficaram ativas (≥ 3 alunos) e quais foram canceladas.

---

## 🔌 Endpoints da API

Todas as rotas, exceto `POST /api/auth/login`, exigem `Authorization: Bearer <token>`.

| Método | Rota | Perfil | Descrição |
|---|---|---|---|
| POST | `/api/auth/login` | público | Login (retorna token e usuário) |
| GET | `/api/auth/me` | todos | Usuário logado |
| POST | `/api/auth/logout` | todos | Invalida o token |
| GET/POST/PUT/DELETE | `/api/alunos[/{id}]` | Secretaria | Manter alunos |
| GET/POST/PUT/DELETE | `/api/professores[/{id}]` | Secretaria | Manter professores |
| GET | `/api/professores/me/disciplinas?curriculoId=` | Professor | Minhas disciplinas no semestre |
| GET | `/api/cursos[/{id}]` | todos | Listar cursos |
| POST/PUT/DELETE | `/api/cursos[/{id}]` | Secretaria | Manter cursos |
| GET | `/api/disciplinas[/{id}]` | todos | Listar disciplinas |
| POST/PUT/DELETE | `/api/disciplinas[/{id}]` | Secretaria | Manter disciplinas |
| GET | `/api/disciplinas/{id}/alunos?curriculoId=` | Professor, Secretaria | Alunos matriculados |
| GET | `/api/curriculos` | todos | Listar currículos |
| GET | `/api/curriculos/vigente` | todos | Currículo com período aberto (204 se nenhum) |
| POST/PUT/DELETE | `/api/curriculos[/{id}]` | Secretaria | Gerar/editar/excluir currículo |
| POST | `/api/curriculos/{id}/abrir-periodo` | Secretaria | Abrir período de matrículas |
| POST | `/api/curriculos/{id}/encerrar-periodo` | Secretaria | Encerrar período (ativa/cancela disciplinas) |
| GET | `/api/matriculas/minhas` | Aluno | Histórico de matrículas |
| POST | `/api/matriculas` | Aluno | Matricular `{disciplinaId, tipo}` |
| PATCH | `/api/matriculas/{id}/cancelar` | Aluno | Cancelar matrícula |
| GET | `/api/cobrancas/minhas` | Aluno | Cobranças por semestre |

Exemplo:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login":"aluno1","senha":"aluno123"}'
```

Erros de regra de negócio retornam **422** no formato:

```json
{ "status": 422, "title": "Regra de negócio violada", "detail": "Limite de 4 disciplinas obrigatórias (1ª opção) atingido" }
```

---

## 📂 Estrutura de Pastas

```
.
├── README.md
├── docs/
│   └── diagramas/                  # Fontes PlantUML dos diagramas UML
│       ├── caso-de-uso.puml
│       ├── classes.puml
│       ├── arquitetura.puml
│       └── sequencia-matricula.puml
├── backend/                        # API Spring Boot
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/universidade/matriculas/
│       │   ├── MatriculasApplication.java
│       │   ├── config/             # DataInitializer (carga inicial)
│       │   ├── controller/         # Endpoints REST
│       │   ├── dto/                # Records de requisição/resposta
│       │   ├── exception/          # Exceções e handler global
│       │   ├── model/              # Documentos e enums do domínio
│       │   ├── repository/         # Spring Data MongoDB
│       │   ├── security/           # SecurityConfig, filtro de token
│       │   └── service/            # Regras de negócio + SistemaCobranca
│       └── resources/
│           └── application.properties
└── frontend/                       # SPA React + Vite
    ├── index.html
    ├── vite.config.ts
    ├── .env.example
    └── src/
        ├── main.tsx / App.tsx      # Entrada e rotas
        ├── index.css               # Apenas @import "tailwindcss"
        ├── types.ts                # Tipos da API
        ├── api/                    # Cliente HTTP e serviços
        ├── auth/                   # Contexto de autenticação
        ├── components/             # Layout, rotas protegidas, UI
        ├── hooks/                  # useCarregar, useAcao
        ├── utils/                  # Formatação e rotas
        └── pages/
            ├── LoginPage.tsx
            ├── aluno/              # Matrícula, Cobranças
            ├── professor/          # Minhas disciplinas
            └── secretaria/         # Currículos, Disciplinas, Cursos, Professores, Alunos
```

---

## 🎥 Demonstração

| Tela | Captura de Tela |
| ---- | --------------- |
| **Login** | ![Tela de Login](./docs/demo/login.png) |
| **Aluno - Matrícula** | ![Tela Aluno - Matrícula](./docs/demo/aluno_matricula.png) |
| **Aluno - Cobranças** | ![Tela Aluno - Cobranças](./docs/demo/aluno_cobrancas.png) |
| **Professor - Disciplinas** | ![Tela Professor - Disciplinas](./docs/demo/professor_disciplinas.png) |
| **Secretária - Currículos** | ![Tela Detalhe do Pedido](./docs/demo/secretaria_curriculos.png) |
| **Secretária - Novo Currículo** | ![Tela Avaliação](./docs/demo/secretaria_novo_curriculo.png) |
| **Secretária - Disciplinas** | ![Tela Contratação](./docs/demo/secretaria_disciplinas.png) |
| **Secretária - Cursos** | ![Tela Créditos](./docs/demo/secretaria_cursos.png) |
| **Secretária - Professores** | ![Tela Créditos](./docs/demo/secretaria_professores.png) |
| **Secretária - Alunos** | ![Tela Créditos](./docs/demo/secretaria_alunos.png) |


## 🔄 Evolução dos Modelos

Registro das alterações feitas nos modelos ao longo do projeto (atualizar a cada entrega/feedback).

| Versão | Entrega | Alterações |
|---|---|---|
| v1 | Modelo de Análise | Casos de uso e histórias de usuário iniciais |
| v2 | Projeto Estrutural | Diagrama de classes e criação do projeto Spring Boot com classes e métodos |
| v3 | Autenticação | Inclusão de `SessaoToken`, `Perfil` e `AutenticacaoService`; login para os três perfis |
| v4 | Protótipo | `PeriodoMatricula` embutido em `Curriculo`; `curriculoId` em `Matricula` para contar inscritos por semestre; status `LOTADA` em disciplina; `SistemaCobranca` como interface; `ItemCobranca` |

**Limitações conhecidas do protótipo**

- O status da disciplina (`ABERTA`, `LOTADA`, `ATIVA`, `CANCELADA`) é um campo único da disciplina e é reiniciado quando um novo período é aberto; um modelo mais completo teria uma "oferta" de disciplina por semestre.
- O sistema de cobranças é simulado (gravado na coleção `cobrancas`).
- O controle de vagas não usa transações; em acesso simultâneo intenso, o limite de 60 poderia ser ultrapassado por poucas unidades.

---

## 🔗 Documentações utilizadas

- [Spring Boot](https://docs.spring.io/spring-boot/index.html)
- [Spring Security](https://docs.spring.io/spring-security/reference/index.html)
- [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/)
- [MongoDB Atlas](https://www.mongodb.com/docs/atlas/)
- [React](https://react.dev/)
- [Vite](https://vite.dev/guide/)
- [Tailwind CSS](https://tailwindcss.com/docs)
- [React Router](https://reactrouter.com/)
- [PlantUML](https://plantuml.com/) e [Mermaid](https://mermaid.js.org/)

---

## 👤 Autor

| Nome | Foto | GitHub | LinkedIn | Gmail |
|---------|----------|-----------------|-------------|-----------|
| Bernardo Guedes  | <div align="center"><img src="https://github.com/Bernardo-Guedes/portfolio/raw/main/docs/images/author.jpg" width="50px" height="50px" style="border-radius: 50%;"></div> | <div align="center"><a href="https://github.com/Bernardo-Guedes"><img src="https://github.com/Bernardo-Guedes/portfolio/raw/main/docs/images/github.png" width="50px" height="50px"></a></div> | <div align="center"><a href="https://www.linkedin.com/in/bernardoguedes"><img src="https://github.com/Bernardo-Guedes/portfolio/raw/main/docs/images/linkedin.png" width="40px" height="40px"></a></div> | <div align="center"><a href="mailto:bguedessilveira@gmail.com"><img src="https://github.com/Bernardo-Guedes/portfolio/raw/main/docs/images/gmail.png" width="45px" height="40px"></a></div> |

---

## 🙏 Agradecimentos

- [**Prof. Dr. João Paulo Aramuni**](https://github.com/joaopauloaramuni) — Pelos valiosos ensinamentos sobre Arquitetura de Software e Padrões de Projeto.

---

## 📄 Licença

Este projeto é distribuído sob a **[Licença MIT](https://opensource.org/licenses/MIT)**.
