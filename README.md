# 🎓 Sistema Escolar

Sistema de gestão universitária desenvolvido em **Java + Spring Boot** com banco de dados **PostgreSQL**.  
Frontend em HTML/CSS/JS puro, servido pelo próprio Spring Boot.

---

## 🏗️ Arquitetura

```
Browser (index.html)
    │  fetch /api/...
    ▼
CadastroController  ← @RestController Spring Boot
    │  chama
    ▼
DAOs (AlunoDAO, ProfessorDAO, MateriaDAO, TurmaDAO)
    │  JdbcTemplate
    ▼
PostgreSQL
```

**Padrão DAO** — toda lógica de acesso ao banco fica nas classes em `com/example/dao/`.  
O `CadastroController` apenas recebe requisições HTTP, delega ao DAO e devolve JSON.

---

## 📁 Estrutura do Projeto

```
SISTEMA-ESCOLAR/
├── banco.sql                              ← script DDL + dados de exemplo
├── projeto/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/
│       │   ├── entity/          ← modelos de domínio (Aluno, Professor, Turma…)
│       │   ├── dao/             ← AlunoDAO, ProfessorDAO, MateriaDAO, TurmaDAO
│       │   ├── util/            ← ConexaoDB (cria tabelas no startup)
│       │   └── projeto/
│       │       ├── ProjetoApplication.java
│       │       └── controller/CadastroController.java
│       └── resources/
│           ├── application.properties
│           └── static/
│               ├── index.html             ← frontend completo
│               └── uploads/fotos/        ← fotos de alunos/professores
```

---

## ⚙️ Pré-requisitos

| Ferramenta | Versão |
|------------|--------|
| Java       | 17+    |
| Maven      | 3.9+   |
| PostgreSQL  | 14+    |

---

## 🚀 Como Executar

### 1. Criar o banco de dados

```bash
psql -U postgres -f banco.sql
```

### 2. Configurar credenciais

Edite `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/sistema_escolar
spring.datasource.username=postgres
spring.datasource.password=SUA_SENHA
```

### 3. Rodar a aplicação

```bash
cd projeto
.\mvnw spring-boot:run

Acesse: **http://localhost:8080**

> As tabelas são criadas automaticamente na primeira execução pela classe `ConexaoDB`.

---

## 📋 Funcionalidades

| Módulo | O que faz |
|--------|-----------|
| **Painel Geral** | Resumo com totais de alunos, professores, matérias e turmas |
| **Alunos** | Cadastro com matrícula gerada automaticamente (ANO + sequencial), upload de foto, inscrição em turmas, avanço de período |
| **Professores** | Cadastro, upload de foto, atribuição a turmas |
| **Matérias** | Cadastro com ementa, listagem expansível |
| **Turmas** | Cadastro com capacidade máxima, consulta de alunos com notas e situação |
| **Notas & Pesos** | Lançamento de 3 notas com pesos customizáveis; média ponderada calculada no PostgreSQL |
| **Ementas** | Listagem expansível de todas as disciplinas com conteúdo programático |
| **Consulta de Turmas** | Selecione qualquer turma e veja lista de alunos com notas e situação (Aprovado ≥ 6,0) |

---

## 🌐 Endpoints da API

```
GET  /api/painel                          → resumo geral
GET  /api/matricula/proxima               → próxima matrícula a ser gerada

GET  /api/alunos                          → lista todos os alunos
POST /api/alunos                          → cadastra (matrícula automática)
GET  /api/alunos/{matricula}              → busca + inscrições
POST /api/alunos/{matricula}/foto         → upload de foto (multipart)
POST /api/alunos/{matricula}/inscrever    → inscreve em turma
POST /api/alunos/{matricula}/completar-periodo

GET  /api/professores
POST /api/professores
POST /api/professores/{id}/foto
POST /api/professores/{id}/atribuir-turma

GET  /api/materias
POST /api/materias

GET  /api/turmas
POST /api/turmas
GET  /api/turmas/{codigo}/alunos          → alunos + notas + situação

POST /api/inscricoes/grade               → lança notas e pesos
```

---

## 👥 Grupo

> Preencha aqui os nomes e matrículas dos integrantes.
