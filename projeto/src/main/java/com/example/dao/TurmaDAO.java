package com.example.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.*;

/**
 * DAO de Turmas, Inscrições e Requisições.
 */
@Repository
public class TurmaDAO {

    @Autowired
    private JdbcTemplate jdbc;

    // ── Turma ───────────────────────────────────────────────────

    public void inserir(long codigo, long codigoMateria, int capacidade) {
        jdbc.update("INSERT INTO turma (codigo, codigo_materia, capacidade) VALUES (?,?,?)",
            codigo, codigoMateria, capacidade);
    }

    public List<Map<String, Object>> listarTodas() {
        return jdbc.queryForList("""
            SELECT t.codigo, m.nome AS disciplina, t.capacidade,
                   COUNT(i.id) AS inscritos
            FROM turma t
            JOIN materia m ON m.codigo = t.codigo_materia
            LEFT JOIN inscricao i ON i.cod_turma = t.codigo
            GROUP BY t.codigo, m.nome, t.capacidade
            ORDER BY m.nome
            """);
    }

    public Optional<Map<String, Object>> buscarPorCodigo(long codigo) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
            SELECT t.codigo, m.nome AS disciplina, t.capacidade,
                   COUNT(i.id) AS inscritos
            FROM turma t
            JOIN materia m ON m.codigo = t.codigo_materia
            LEFT JOIN inscricao i ON i.cod_turma = t.codigo
            WHERE t.codigo = ?
            GROUP BY t.codigo, m.nome, t.capacidade
            """, codigo);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    public boolean codigoExiste(long codigo) {
        Integer c = jdbc.queryForObject(
            "SELECT COUNT(*) FROM turma WHERE codigo = ?", Integer.class, codigo);
        return c != null && c > 0;
    }

    public boolean deletar(long codigo) {
        jdbc.update("DELETE FROM inscricao  WHERE cod_turma = ?", codigo);
        jdbc.update("DELETE FROM requisicao WHERE cod_turma = ?", codigo);
        return jdbc.update("DELETE FROM turma WHERE codigo = ?", codigo) > 0;
    }

    // ── Inscrição (Aluno <-> Turma) ─────────────────────────────

    public void inscreverAluno(long matricula, long codTurma) {
        jdbc.update("""
            INSERT INTO inscricao (matricula, cod_turma)
            VALUES (?,?)
            ON CONFLICT (matricula, cod_turma) DO NOTHING
            """, matricula, codTurma);
    }

    public boolean alunoInscrito(long matricula, long codTurma) {
        Integer c = jdbc.queryForObject(
            "SELECT COUNT(*) FROM inscricao WHERE matricula=? AND cod_turma=?",
            Integer.class, matricula, codTurma);
        return c != null && c > 0;
    }

    public int contarInscritos(long codTurma) {
        Integer c = jdbc.queryForObject(
            "SELECT COUNT(*) FROM inscricao WHERE cod_turma=?", Integer.class, codTurma);
        return c != null ? c : 0;
    }

    public int capacidadeTurma(long codTurma) {
        Integer c = jdbc.queryForObject(
            "SELECT capacidade FROM turma WHERE codigo=?", Integer.class, codTurma);
        return c != null ? c : 0;
    }

    /**
     * Lista alunos de uma turma com notas, pesos, média e situação.
     */
    public List<Map<String, Object>> listarAlunosDaTurma(long codTurma) {
        return jdbc.queryForList("""
            SELECT p.nome, i.matricula,
                   i.nota1, i.nota2, i.nota3,
                   i.peso1, i.peso2, i.peso3,
                   i.faltas, i.id AS id_inscricao,
                   ROUND(
                     (i.nota1*i.peso1 + i.nota2*i.peso2 + i.nota3*i.peso3)
                     / NULLIF(i.peso1+i.peso2+i.peso3, 0)
                   , 2) AS media
            FROM inscricao i
            JOIN aluno a ON a.matricula = i.matricula
            JOIN pessoa p ON p.cpf = a.cpf
            WHERE i.cod_turma = ?
            ORDER BY p.nome
            """, codTurma);
    }

    /**
     * Atualiza notas e pesos de uma inscrição; recalcula media no banco.
     */
    public void atualizarNotasEPesos(long matricula, long codTurma,
            float n1, float n2, float n3, float p1, float p2, float p3) {
        jdbc.update("""
            UPDATE inscricao
            SET nota1=?, nota2=?, nota3=?, peso1=?, peso2=?, peso3=?
            WHERE matricula=? AND cod_turma=?
            """, n1, n2, n3, p1, p2, p3, matricula, codTurma);
    }

    /** Média ponderada calculada pelo banco. */
    public double calcularMedia(long matricula, long codTurma) {
        Double m = jdbc.queryForObject("""
            SELECT ROUND(
              (nota1*peso1 + nota2*peso2 + nota3*peso3)
              / NULLIF(peso1+peso2+peso3, 0)
            , 2) FROM inscricao WHERE matricula=? AND cod_turma=?
            """, Double.class, matricula, codTurma);
        return m != null ? m : 0.0;
    }

    // ── Requisição (Professor <-> Turma) ────────────────────────

    public void atribuirProfessor(long idProf, long codTurma) {
        jdbc.update("""
            INSERT INTO requisicao (id_prof, cod_turma)
            VALUES (?,?)
            ON CONFLICT (id_prof, cod_turma) DO NOTHING
            """, idProf, codTurma);
    }

    public boolean professorAtribuido(long idProf, long codTurma) {
        Integer c = jdbc.queryForObject(
            "SELECT COUNT(*) FROM requisicao WHERE id_prof=? AND cod_turma=?",
            Integer.class, idProf, codTurma);
        return c != null && c > 0;
    }
}
