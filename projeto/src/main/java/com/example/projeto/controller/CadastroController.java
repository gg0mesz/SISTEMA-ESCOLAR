package com.example.projeto.controller;

import com.example.dao.*;
import com.example.entity.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

/**
 * REST Controller principal do Sistema Escolar.
 *
 * Todos os dados são persistidos via DAO no PostgreSQL.
 * O frontend (index.html) consome esta API em /api/...
 *
 * Endpoints:
 *   GET  /api/alunos                          → lista todos
 *   POST /api/alunos                          → cadastra (matrícula gerada automaticamente)
 *   GET  /api/alunos/{matricula}              → busca + inscrições
 *   POST /api/alunos/{matricula}/foto         → upload de foto
 *   POST /api/alunos/{matricula}/inscrever    → inscreve em turma
 *   POST /api/alunos/{matricula}/completar-periodo
 *
 *   GET  /api/professores                     → lista todos
 *   POST /api/professores                     → cadastra
 *   POST /api/professores/{id}/foto           → upload de foto
 *   POST /api/professores/{id}/atribuir-turma
 *
 *   GET  /api/materias                        → lista todas
 *   POST /api/materias                        → cadastra
 *
 *   GET  /api/turmas                          → lista todas
 *   POST /api/turmas                          → cadastra
 *   GET  /api/turmas/{codigo}/alunos          → alunos + notas
 *
 *   POST /api/inscricoes/grade               → lança/atualiza notas e pesos
 *
 *   GET  /api/painel                          → resumo geral (dashboard)
 *   GET  /api/matricula/proxima               → retorna próxima matrícula gerada
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class CadastroController {

    @Autowired private AlunoDAO    alunoDAO;
    @Autowired private ProfessorDAO professorDAO;
    @Autowired private MateriaDAO   materiaDAO;
    @Autowired private TurmaDAO     turmaDAO;

    // ── Utilitário de path para uploads ────────────────────────

    /** Diretório onde as fotos são salvas dentro de src/main/resources/static/ */
    private static final String UPLOAD_DIR = "src/main/resources/static/uploads/fotos/";

    private String salvarFoto(MultipartFile file, String nomeBase) throws IOException {
        if (file == null || file.isEmpty()) return null;
        Files.createDirectories(Paths.get(UPLOAD_DIR));
        String ext = Optional.ofNullable(file.getOriginalFilename())
            .filter(n -> n.contains("."))
            .map(n -> n.substring(n.lastIndexOf('.')))
            .orElse(".jpg");
        String nome = nomeBase + ext;
        file.transferTo(Paths.get(UPLOAD_DIR + nome));
        return "uploads/fotos/" + nome;
    }

    // ══════════════════════════════════════════════════════════
    //  MATRÍCULA — geração automática
    // ══════════════════════════════════════════════════════════

    @GetMapping("/matricula/proxima")
    public ResponseEntity<?> proximaMatricula() {
        return ResponseEntity.ok(Map.of("matricula", alunoDAO.gerarMatricula()));
    }

    // ══════════════════════════════════════════════════════════
    //  ALUNOS
    // ══════════════════════════════════════════════════════════

    @GetMapping("/alunos")
    public ResponseEntity<?> listarAlunos() {
        List<Map<String, Object>> alunos = alunoDAO.listarTodos();
        // Adiciona inscrições de cada aluno
        for (Map<String, Object> a : alunos) {
            long mat = ((Number) a.get("matricula")).longValue();
            a.put("inscricoes", alunoDAO.listarInscricoes(mat));
        }
        return ResponseEntity.ok(alunos);
    }

    @GetMapping("/alunos/{matricula}")
    public ResponseEntity<?> buscarAluno(@PathVariable long matricula) {
        return alunoDAO.buscarPorMatricula(matricula)
            .map(a -> {
                a.put("inscricoes", alunoDAO.listarInscricoes(matricula));
                return ResponseEntity.ok(a);
            })
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Cadastra aluno. Matrícula gerada automaticamente no backend — o campo
     * "matricula" enviado pelo front é ignorado; o backend gera e devolve.
     */
    @PostMapping("/alunos")
    public ResponseEntity<?> cadastrarAluno(@RequestBody Map<String, Object> body) {
        try {
            long cpf = Long.parseLong(body.get("cpf").toString().replaceAll("\\D", ""));
            if (alunoDAO.cpfExiste(cpf))
                return bad("CPF já cadastrado como aluno.");

            long matricula = alunoDAO.gerarMatricula();

            Aluno aluno = new Aluno(
                (String) body.get("nome"),
                cpf,
                (String) body.get("endereco"),
                body.getOrDefault("foto_path", "uploads/fotos/default_aluno.png").toString(),
                (String) body.get("email"),
                (String) body.get("senha"),
                matricula
            );
            alunoDAO.inserir(aluno);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success",   true,
                "message",   "Aluno cadastrado com sucesso!",
                "matricula", matricula,
                "aluno",     Map.of("nome", aluno.getNome(),
                                    "email", aluno.getEmail(),
                                    "matricula", matricula)
            ));
        } catch (Exception e) {
            return bad("Erro ao cadastrar aluno: " + e.getMessage());
        }
    }

    /** Upload de foto de aluno via multipart */
    @PostMapping("/alunos/{matricula}/foto")
    public ResponseEntity<?> uploadFotoAluno(
            @PathVariable long matricula,
            @RequestParam("foto") MultipartFile file) {
        try {
            String path = salvarFoto(file, "aluno_" + matricula);
            if (path != null) alunoDAO.atualizarFoto(matricula, path);
            return ResponseEntity.ok(Map.of("success", true, "foto_path", path));
        } catch (IOException e) {
            return bad("Erro no upload: " + e.getMessage());
        }
    }

    @PostMapping("/alunos/{matricula}/inscrever")
    public ResponseEntity<?> inscreverAluno(
            @PathVariable long matricula,
            @RequestBody Map<String, Object> body) {
        try {
            long codTurma = Long.parseLong(body.get("codigoTurma").toString());

            if (alunoDAO.buscarPorMatricula(matricula).isEmpty())
                return ResponseEntity.status(404).body(Map.of("message", "Aluno não encontrado."));
            if (turmaDAO.buscarPorCodigo(codTurma).isEmpty())
                return ResponseEntity.status(404).body(Map.of("message", "Turma não encontrada."));
            if (turmaDAO.alunoInscrito(matricula, codTurma))
                return bad("Aluno já inscrito nesta turma.");
            if (turmaDAO.contarInscritos(codTurma) >= turmaDAO.capacidadeTurma(codTurma))
                return bad("Turma cheia!");

            turmaDAO.inscreverAluno(matricula, codTurma);
            return ResponseEntity.ok(Map.of("success", true, "message", "Aluno inscrito com sucesso!"));
        } catch (Exception e) {
            return bad("Erro ao inscrever: " + e.getMessage());
        }
    }

    @PostMapping("/alunos/{matricula}/completar-periodo")
    public ResponseEntity<?> completarPeriodo(@PathVariable long matricula) {
        try {
            alunoDAO.completarPeriodo(matricula);
            return ResponseEntity.ok(Map.of("success", true, "message", "Período concluído!"));
        } catch (Exception e) {
            return bad("Erro: " + e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════
    //  PROFESSORES
    // ══════════════════════════════════════════════════════════

    @GetMapping("/professores")
    public ResponseEntity<?> listarProfessores() {
        List<Map<String, Object>> profs = professorDAO.listarTodos();
        for (Map<String, Object> p : profs) {
            long id = ((Number) p.get("id")).longValue();
            p.put("turmas", professorDAO.listarTurmas(id));
        }
        return ResponseEntity.ok(profs);
    }

    @PostMapping("/professores")
    public ResponseEntity<?> cadastrarProfessor(@RequestBody Map<String, Object> body) {
        try {
            long id = Long.parseLong(body.get("id").toString());
            if (professorDAO.idExiste(id))
                return bad("ID de professor já cadastrado.");

            long cpf = Long.parseLong(body.get("cpf").toString().replaceAll("\\D", ""));
            Professor prof = new Professor(
                (String) body.get("nome"),
                cpf,
                (String) body.get("endereco"),
                body.getOrDefault("foto_path", "uploads/fotos/default_prof.png").toString(),
                (String) body.get("email"),
                (String) body.get("senha"),
                id,
                Float.parseFloat(body.get("salario").toString())
            );
            professorDAO.inserir(prof);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success",   true,
                "message",   "Professor cadastrado!",
                "professor", Map.of("nome", prof.getNome(), "id", prof.getId())
            ));
        } catch (Exception e) {
            return bad("Erro ao cadastrar professor: " + e.getMessage());
        }
    }

    @PostMapping("/professores/{id}/foto")
    public ResponseEntity<?> uploadFotoProf(
            @PathVariable long id,
            @RequestParam("foto") MultipartFile file) {
        try {
            String path = salvarFoto(file, "prof_" + id);
            if (path != null) professorDAO.atualizarFoto(id, path);
            return ResponseEntity.ok(Map.of("success", true, "foto_path", path));
        } catch (IOException e) {
            return bad("Erro no upload: " + e.getMessage());
        }
    }

    @PostMapping("/professores/{id}/atribuir-turma")
    public ResponseEntity<?> atribuirTurma(
            @PathVariable long id,
            @RequestBody Map<String, Object> body) {
        try {
            long codTurma = Long.parseLong(body.get("codigoTurma").toString());
            if (professorDAO.buscarPorId(id).isEmpty())
                return ResponseEntity.status(404).body(Map.of("message", "Professor não encontrado."));
            if (turmaDAO.buscarPorCodigo(codTurma).isEmpty())
                return ResponseEntity.status(404).body(Map.of("message", "Turma não encontrada."));
            if (turmaDAO.professorAtribuido(id, codTurma))
                return bad("Professor já leciona nesta turma.");

            turmaDAO.atribuirProfessor(id, codTurma);
            return ResponseEntity.ok(Map.of("success", true, "message", "Professor atribuído!"));
        } catch (Exception e) {
            return bad("Erro: " + e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════
    //  MATÉRIAS
    // ══════════════════════════════════════════════════════════

    @GetMapping("/materias")
    public ResponseEntity<?> listarMaterias() {
        return ResponseEntity.ok(materiaDAO.listarTodas());
    }

    @PostMapping("/materias")
    public ResponseEntity<?> cadastrarMateria(@RequestBody Map<String, Object> body) {
        try {
            long codigo = Long.parseLong(body.get("codigo").toString());
            if (materiaDAO.codigoExiste(codigo))
                return bad("Código de matéria já existe.");
            materiaDAO.inserir(codigo, (String) body.get("nome"), (String) body.get("ementa"));
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true, "message", "Matéria criada!",
                "materia", Map.of("codigo", codigo, "nome", body.get("nome"))
            ));
        } catch (Exception e) {
            return bad("Erro: " + e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════
    //  TURMAS
    // ══════════════════════════════════════════════════════════

    @GetMapping("/turmas")
    public ResponseEntity<?> listarTurmas() {
        return ResponseEntity.ok(turmaDAO.listarTodas());
    }

    @GetMapping("/turmas/{codigo}/alunos")
    public ResponseEntity<?> alunosDaTurma(@PathVariable long codigo) {
        return ResponseEntity.ok(turmaDAO.listarAlunosDaTurma(codigo));
    }

    @PostMapping("/turmas")
    public ResponseEntity<?> cadastrarTurma(@RequestBody Map<String, Object> body) {
        try {
            long codigo        = Long.parseLong(body.get("codigo").toString());
            long codMateria    = Long.parseLong(body.get("codigoMateria").toString());
            int  capacidade    = Integer.parseInt(body.getOrDefault("capacidade", 30).toString());

            if (turmaDAO.codigoExiste(codigo))
                return bad("Turma com este código já existe.");
            if (materiaDAO.buscarPorCodigo(codMateria).isEmpty())
                return bad("Matéria não encontrada.");

            turmaDAO.inserir(codigo, codMateria, capacidade);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true, "message", "Turma criada!",
                "turma", Map.of("codigo", codigo, "capacidade", capacidade)
            ));
        } catch (Exception e) {
            return bad("Erro: " + e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════
    //  NOTAS E PESOS
    // ══════════════════════════════════════════════════════════

    @PostMapping("/inscricoes/grade")
    public ResponseEntity<?> atualizarNotasEPesos(@RequestBody Map<String, Object> body) {
        try {
            long matricula  = Long.parseLong(body.get("matricula").toString());
            long codTurma   = Long.parseLong(body.get("codigoTurma").toString());

            List<?> notas = (List<?>) body.get("notas");
            List<?> pesos = (List<?>) body.get("pesos");

            float n1 = Float.parseFloat(notas.get(0).toString());
            float n2 = Float.parseFloat(notas.get(1).toString());
            float n3 = Float.parseFloat(notas.get(2).toString());
            float p1 = Float.parseFloat(pesos.get(0).toString());
            float p2 = Float.parseFloat(pesos.get(1).toString());
            float p3 = Float.parseFloat(pesos.get(2).toString());

            // Se ainda não inscrito, inscreve antes de lançar nota
            if (!turmaDAO.alunoInscrito(matricula, codTurma)) {
                if (alunoDAO.buscarPorMatricula(matricula).isEmpty())
                    return ResponseEntity.status(404).body(Map.of("message", "Aluno não encontrado."));
                if (turmaDAO.buscarPorCodigo(codTurma).isEmpty())
                    return ResponseEntity.status(404).body(Map.of("message", "Turma não encontrada."));
                turmaDAO.inscreverAluno(matricula, codTurma);
            }

            turmaDAO.atualizarNotasEPesos(matricula, codTurma, n1, n2, n3, p1, p2, p3);
            double media = turmaDAO.calcularMedia(matricula, codTurma);

            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Notas e pesos atualizados!",
                "media",   media,
                "notas",   new float[]{n1, n2, n3},
                "pesos",   new float[]{p1, p2, p3}
            ));
        } catch (Exception e) {
            return bad("Erro ao atualizar notas: " + e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════
    //  PAINEL (dashboard)
    // ══════════════════════════════════════════════════════════

    @GetMapping("/painel")
    public ResponseEntity<?> painel() {
        return ResponseEntity.ok(Map.of(
            "totalAlunos",    alunoDAO.listarTodos().size(),
            "totalProfessores", professorDAO.listarTodos().size(),
            "totalMaterias",  materiaDAO.listarTodas().size(),
            "totalTurmas",    turmaDAO.listarTodas().size(),
            "alunos",         alunoDAO.listarTodos(),
            "turmas",         turmaDAO.listarTodas(),
            "materias",       materiaDAO.listarTodas()
        ));
    }

    // ── helper ─────────────────────────────────────────────────

    private ResponseEntity<Map<String, Object>> bad(String msg) {
        return ResponseEntity.badRequest().body(Map.of("message", msg));
    }
}
