package com.example.projeto.controller;

import com.example.entity.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class CadastroController {

    private static final List<Aluno> alunos = new ArrayList<>();
    private static final List<Professor> professores = new ArrayList<>();
    private static final List<Materia> materias = new ArrayList<>();
    private static final List<Turma> turmas = new ArrayList<>();
    
    static {
        // Pré-popula dados iniciais para demonstração
        Materia m1 = new Materia(101, "Cálculo I", "Ementa de Cálculo I");
        Materia m2 = new Materia(102, "Algoritmos", "Ementa de Algoritmos");
        Materia m3 = new Materia(103, "Física Geral", "Ementa de Física");
        
        materias.add(m1);
        materias.add(m2);
        materias.add(m3);
        
        Turma t1 = new Turma(201, m1, 30);
        Turma t2 = new Turma(202, m2, 25);
        Turma t3 = new Turma(203, m3, 20);
        
        turmas.add(t1);
        turmas.add(t2);
        turmas.add(t3);

        // Aluno inicial para teste
        Aluno a1 = new Aluno("João Silva", 123456789, "Rua das Flores, 123", "joao.png", "joao@escola.com", "123456", 2026001L);
        alunos.add(a1);
        new Inscricao(t1, a1, LocalDate.now());
        new Inscricao(t2, a1, LocalDate.now());
    }

    @PostMapping("/alunos")
    public ResponseEntity<?> cadastrarAluno(@RequestBody Map<String, Object> body) {
        try {
            String nome = (String) body.get("nome");
            int cpf = Integer.parseInt(body.get("cpf").toString());
            String endereco = (String) body.get("endereco");
            String fotoPath = body.containsKey("foto_path") ? (String) body.get("foto_path") : "default.png";
            String email = (String) body.get("email");
            String senha = (String) body.get("senha");
            long matricula = Long.parseLong(body.get("matricula").toString());
            
            if (alunos.stream().anyMatch(a -> a.getMatricula() == matricula)) {
                return ResponseEntity.badRequest().body(Map.of("message", "Matrícula já cadastrada."));
            }

            Aluno aluno = new Aluno(nome, cpf, endereco, fotoPath, email, senha, matricula);
            alunos.add(aluno);
            
            // Inscreve na primeira turma automaticamente
            if (!turmas.isEmpty()) {
                new Inscricao(turmas.get(0), aluno, LocalDate.now());
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true,
                "message", "Aluno cadastrado com sucesso!",
                "aluno", Map.of(
                    "nome", aluno.getNome(),
                    "email", aluno.getEmail(),
                    "matricula", aluno.getMatricula()
                )
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Erro ao cadastrar aluno: " + e.getMessage()));
        }
    }

    @PostMapping("/professores")
    public ResponseEntity<?> cadastrarProfessor(@RequestBody Map<String, Object> body) {
        try {
            String nome = (String) body.get("nome");
            int cpf = Integer.parseInt(body.get("cpf").toString());
            String endereco = (String) body.get("endereco");
            String fotoPath = body.containsKey("foto_path") ? (String) body.get("foto_path") : "default.png";
            String email = (String) body.get("email");
            String senha = (String) body.get("senha");
            long id = Long.parseLong(body.get("id").toString());
            float salario = Float.parseFloat(body.get("salario").toString());
            
            if (professores.stream().anyMatch(p -> p.getId() == id)) {
                return ResponseEntity.badRequest().body(Map.of("message", "ID de Professor já cadastrado."));
            }

            Professor professor = new Professor(nome, cpf, endereco, fotoPath, email, senha, id, salario);
            professores.add(professor);
            
            // Associa à primeira turma
            if (!turmas.isEmpty()) {
                new Requisicao(turmas.get(0), professor, LocalDate.now());
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true,
                "message", "Professor cadastrado com sucesso!",
                "professor", Map.of(
                    "nome", professor.getNome(),
                    "email", professor.getEmail(),
                    "id", professor.getId()
                )
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Erro ao cadastrar professor: " + e.getMessage()));
        }
    }

    @GetMapping("/alunos")
    public ResponseEntity<?> listarAlunos() {
        List<Map<String, Object>> res = new ArrayList<>();
        for (Aluno a : alunos) {
            List<Map<String, Object>> inscricoesList = new ArrayList<>();
            try {
                List<Inscricao> inscs = a.getPeriodo(a.getPeriodoAtivo() - 1);
                for (Inscricao ins : inscs) {
                    Optional<Turma> optT = turmas.stream().filter(t -> t.getCodigo() == ins.getID()).findFirst();
                    String discNome = optT.isPresent() ? optT.get().getDisciplina().getNome() : "Turma " + ins.getID();
                    inscricoesList.add(Map.of(
                        "codigoTurma", ins.getID(),
                        "disciplina", discNome,
                        "faltas", ins.getFaltas(),
                        "media", ins.getMedia(),
                        "notas", ins.getNotas(),
                        "pesos", ins.getPesos()
                    ));
                }
            } catch (Exception e) {
                // Ignore errors from empty periods
            }
            
            res.add(Map.of(
                "nome", a.getNome(),
                "cpf", a.getCPF(),
                "endereco", a.getEndereco(),
                "fotoPath", a.getFoto(),
                "email", a.getEmail(),
                "matricula", a.getMatricula(),
                "periodoAtivo", a.getPeriodoAtivo(),
                "inscricoes", inscricoesList
            ));
        }
        return ResponseEntity.ok(res);
    }

    @GetMapping("/professores")
    public ResponseEntity<?> listarProfessores() {
        List<Map<String, Object>> res = new ArrayList<>();
        for (Professor p : professores) {
            res.add(Map.of(
                "nome", p.getNome(),
                "cpf", p.getCPF(),
                "endereco", p.getEndereco(),
                "email", p.getEmail(),
                "id", p.getId(),
                "salario", p.getSalario()
            ));
        }
        return ResponseEntity.ok(res);
    }

    @GetMapping("/turmas")
    public ResponseEntity<?> listarTurmas() {
        List<Map<String, Object>> res = new ArrayList<>();
        for (Turma t : turmas) {
            res.add(Map.of(
                "codigo", t.getCodigo(),
                "disciplina", t.getDisciplina().getNome(),
                "capacidade", t.getCapacidade()
            ));
        }
        return ResponseEntity.ok(res);
    }

    @PostMapping("/inscricoes/grade")
    public ResponseEntity<?> atualizarNotasEPesos(@RequestBody Map<String, Object> body) {
        try {
            long matricula = Long.parseLong(body.get("matricula").toString());
            long codigoTurma = Long.parseLong(body.get("codigoTurma").toString());
            
            List<?> notasInput = (List<?>) body.get("notas");
            float[] newNotas = new float[3];
            for (int i = 0; i < 3; i++) {
                newNotas[i] = Float.parseFloat(notasInput.get(i).toString());
            }

            List<?> pesosInput = (List<?>) body.get("pesos");
            float[] newPesos = new float[3];
            for (int i = 0; i < 3; i++) {
                newPesos[i] = Float.parseFloat(pesosInput.get(i).toString());
            }

            Optional<Aluno> optAluno = alunos.stream().filter(a -> a.getMatricula() == matricula).findFirst();
            if (optAluno.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Aluno não encontrado."));
            }
            Aluno aluno = optAluno.get();

            Inscricao targetInscricao = null;
            List<Inscricao> inscs = aluno.getPeriodo(aluno.getPeriodoAtivo() - 1);
            for (Inscricao ins : inscs) {
                if (ins.getID() == codigoTurma) {
                    targetInscricao = ins;
                    break;
                }
            }

            if (targetInscricao == null) {
                Optional<Turma> optTurma = turmas.stream().filter(t -> t.getCodigo() == codigoTurma).findFirst();
                if (optTurma.isEmpty()) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Turma não encontrada."));
                }
                targetInscricao = new Inscricao(optTurma.get(), aluno, LocalDate.now());
            }

            // Atualiza notas
            for (int i = 0; i < 3; i++) {
                targetInscricao.setNota(newNotas[i], i + 1);
            }
            
            // Atualiza pesos
            targetInscricao.setPesos(newPesos);
            
            // Recalcula média
            targetInscricao.atualizarMedia();

            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Notas e Pesos atualizados com sucesso!",
                "media", targetInscricao.getMedia(),
                "notas", targetInscricao.getNotas(),
                "pesos", targetInscricao.getPesos()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Erro ao atualizar notas e pesos: " + e.getMessage()));
        }
    }
}
