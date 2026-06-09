package com.example.dao;

import com.example.entity.Professor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.*;

/**
 * DAO de Professores.
 * Toda comunicação com as tabelas 'pessoa' e 'professor' passa por aqui.
 */
@Repository
public class ProfessorDAO {

    @Autowired
    private JdbcTemplate jdbc;

    // ── INSERT ──────────────────────────────────────────────────

    public void inserir(Professor prof) {
        jdbc.update("""
            INSERT INTO pessoa (cpf, nome, endereco, foto_path, email, senha, tipo)
            VALUES (?,?,?,?,?,?,'PROFESSOR')
            ON CONFLICT (cpf) DO NOTHING
            """,
            prof.getCPF(), prof.getNome(), prof.getEndereco(),
            prof.getFoto(), prof.getEmail(), prof.getSenha()
        );
        jdbc.update("""
            INSERT INTO professor (id, cpf, salario) VALUES (?,?,?)
            """,
            prof.getId(), prof.getCPF(), prof.getSalario()
        );
    }

    // ── SELECT ──────────────────────────────────────────────────

    public List<Map<String, Object>> listarTodos() {
        return jdbc.queryForList("""
            SELECT p.cpf, p.nome, p.endereco, p.foto_path, p.email,
                   pr.id, pr.salario
            FROM professor pr JOIN pessoa p ON p.cpf = pr.cpf
            ORDER BY p.nome
            """);
    }

    public Optional<Map<String, Object>> buscarPorId(long id) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
            SELECT p.cpf, p.nome, p.endereco, p.foto_path, p.email,
                   pr.id, pr.salario
            FROM professor pr JOIN pessoa p ON p.cpf = pr.cpf
            WHERE pr.id = ?
            """, id);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    /** Turmas que o professor leciona. */
    public List<Map<String, Object>> listarTurmas(long idProf) {
        return jdbc.queryForList("""
            SELECT t.codigo AS cod_turma, m.nome AS disciplina,
                   r.data_req
            FROM requisicao r
            JOIN turma   t ON t.codigo = r.cod_turma
            JOIN materia m ON m.codigo = t.codigo_materia
            WHERE r.id_prof = ?
            ORDER BY m.nome
            """, idProf);
    }

    // ── UPDATE ──────────────────────────────────────────────────

    public void atualizarFoto(long id, String fotoPath) {
        jdbc.update("""
            UPDATE pessoa SET foto_path = ?
            WHERE cpf = (SELECT cpf FROM professor WHERE id = ?)
            """, fotoPath, id);
    }

    // ── DELETE ──────────────────────────────────────────────────

    public boolean deletar(long id) {
        jdbc.update("DELETE FROM requisicao WHERE id_prof = ?", id);
        long cpf = jdbc.queryForObject(
            "SELECT cpf FROM professor WHERE id = ?", Long.class, id);
        int rows = jdbc.update("DELETE FROM professor WHERE id = ?", id);
        jdbc.update("DELETE FROM pessoa WHERE cpf = ? AND tipo = 'PROFESSOR'", cpf);
        return rows > 0;
    }

    public boolean idExiste(long id) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM professor WHERE id = ?", Integer.class, id);
        return count != null && count > 0;
    }
}
