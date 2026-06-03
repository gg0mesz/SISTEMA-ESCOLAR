# 🏫 Sistema Escolar Premium

Este é um sistema de gestão acadêmica completo que integra um backend robusto em **Java (Spring Boot)** com uma interface frontend moderna com design **Glassmorphic** (HTML5/CSS3/JavaScript). A interface é servida diretamente pelo classpath estático da aplicação, mantendo a aplicação modular, portátil e padrão.

O sistema gerencia o cadastro de alunos e professores, matrícula em turmas e lançamento de notas/pesos com cálculo automático de média ponderada e validação de regras acadêmicas críticas.

---

## 🚀 Como Executar o Projeto

### Pré-requisitos
- **Java JDK 17** ou superior instalado.
- Se o seu sistema não tiver `JAVA_HOME` configurado globalmente nas variáveis de ambiente, configure o terminal apontando para a JDK do sistema (como a do Android Studio):
  `C:\Program Files\Android\Android Studio\jbr`

### 💻 Rodando a Aplicação
Abra o terminal (PowerShell ou Command Prompt) na pasta raiz do projeto e execute os seguintes comandos:

1. **Defina a variável `JAVA_HOME` no terminal (se necessário):**
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
   ```

2. **Navegue até a pasta do projeto Spring Boot:**
   ```powershell
   cd projeto
   ```

3. **Inicie o servidor de desenvolvimento:**
   ```powershell
   ./mvnw spring-boot:run
   ```

O servidor Java iniciará na porta **8080**.

4. **Acesse o Painel de Controle:**
   Abra o seu navegador e acesse:
   [http://localhost:8080/](http://localhost:8080/)

---

## 🧪 Como Executar os Testes Automatizados (JUnit)
Os testes unitários cobrem e garantem a integridade das regras críticas da aplicação, incluindo cálculo de média ponderada, controle de limite de vagas de uma turma, progressão de período dos estudantes e vínculos de professores.

No terminal, na pasta `projeto`, execute:
```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"; ./mvnw clean test
```

---

## 🛠️ Tecnologias e Arquitetura

- **Backend**: Java 17, Spring Boot 4.0.6, Spring Web MVC (APIs RESTful).
- **Frontend**: HTML5 Semântico, CSS3 customizado (layout responsivo com media queries, custom scrollbars e design moderno de glassmorphism), JavaScript (Fetch API assíncrona).
- **Armazenamento**: Estruturas de dados em memória persistidas estaticamente em `CadastroController` para simplificar a demonstração inicial e agilizar a execução.

### Principais Classes de Domínio
- [Aluno.java](file:///c:/Users/gabrielf/.gemini/antigravity/scratch/SISTEMA-ESCOLAR/projeto/src/main/java/com/example/entity/Aluno.java): Controla o período acadêmico ativo e o histórico bidimensional de turmas cursadas por semestre.
- [Professor.java](file:///c:/Users/gabrielf/.gemini/antigravity/scratch/SISTEMA-ESCOLAR/projeto/src/main/java/com/example/entity/Professor.java): Gerencia a remuneração e a vinculação de disciplinas lecionadas.
- [Turma.java](file:///c:/Users/gabrielf/.gemini/antigravity/scratch/SISTEMA-ESCOLAR/projeto/src/main/java/com/example/entity/Turma.java): Controla a capacidade limite de discentes, lançando exceção (`ArrayIndexOutOfBoundsException("Turma Cheia")`) ao exceder a capacidade.
- [Inscricao.java](file:///c:/Users/gabrielf/.gemini/antigravity/scratch/SISTEMA-ESCOLAR/projeto/src/main/java/com/example/entity/Inscricao.java): Associa um aluno a uma turma, permitindo salvar notas e pesos, calculando a média ponderada dinamicamente.
- [CadastroController.java](file:///c:/Users/gabrielf/.gemini/antigravity/scratch/SISTEMA-ESCOLAR/projeto/src/main/java/com/example/projeto/controller/CadastroController.java): Centraliza os endpoints da API REST, gerenciando a persistência e as consultas do sistema.
