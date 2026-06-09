package com.example.dao;

import com.example.entity.Aluno;
import com.example.entity.Inscricao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.*;

/**
 * DAO de Alunos.
 * Toda comunicação com as tabelas 'pessoa' e 'aluno' passa por aqui.
 */
@Repository
public class AlunoDAO {

    @Autowired
    private JdbcTemplate jdbc;

    // ── Matrícula automática ────────────────────────────────────

    /**
     * Gera matrícula no formato ANO + sequencial de 4 dígitos.
     * Ex: 20250001, 20250002 …
     */
    public long gerarMatricula() {
        int ano = LocalDate.now().getYear();
        Long seq = jdbc.queryForObject("SELECT nextval('seq_matricula')", Long.class);
        return Long.parseLong(ano + String.format("%04d", seq));
    }

    // ── INSERT ──────────────────────────────────────────────────

    public void inserir(Aluno aluno) {
        // 1. Insere na tabela pessoa
        jdbc.update("""
            INSERT INTO pessoa (cpf, nome, endereco, foto_path, email, senha, tipo)
            VALUES (?,?,?,?,?,?,'ALUNO')
            ON CONFLICT (cpf) DO NOTHING
            """,
            aluno.getCPF(), aluno.getNome(), aluno.getEndereco(),
            aluno.getFoto(), aluno.getEmail(), aluno.getSenha()
        );
        // 2. Insere na tabela aluno
        jdbc.update("""
            INSERT INTO aluno (matricula, cpf, periodo_ativo)
            VALUES (?,?,1)
            """,
            aluno.getMatricula(), aluno.getCPF()
        );
    }

    // ── SELECT ──────────────────────────────────────────────────

    public Optional<Map<String, Object>> buscarPorMatricula(long matricula) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
            SELECT p.cpf, p.nome, p.endereco, p.foto_path, p.email,
                   a.matricula, a.periodo_ativo
            FROM aluno a JOIN pessoa p ON p.cpf = a.cpf
            WHERE a.matricula = ?
            """, matricula);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    public List<Map<String, Object>> listarTodos() {
        return jdbc.queryForList("""
            SELECT p.cpf, p.nome, p.endereco, p.foto_path, p.email,
                   a.matricula, a.periodo_ativo
            FROM aluno a JOIN pessoa p ON p.cpf = a.cpf
            ORDER BY p.nome
            """);
    }

    /**
     * Retorna inscrições do aluno (matérias + notas + média calculada) no período ativo.
     */
    public List<Map<String, Object>> listarInscricoes(long matricula) {
        return jdbc.queryForList("""
            SELECT i.id, i.cod_turma, m.nome AS disciplina,
                   i.nota1, i.nota2, i.nota3,
                   i.peso1, i.peso2, i.peso3,
                   i.faltas,
                   ROUND(
                     (i.nota1*i.peso1 + i.nota2*i.peso2 + i.nota3*i.peso3)
                     / NULLIF(i.peso1+i.peso2+i.peso3, 0)
                   , 2) AS media
            FROM inscricao i
            JOIN turma   t ON t.codigo = i.cod_turma
            JOIN materia m ON m.codigo = t.codigo_materia
            WHERE i.matricula = ?
            ORDER BY m.nome
            """, matricula);
    }

    // ── UPDATE ──────────────────────────────────────────────────

    public void atualizarFoto(long matricula, String fotoPath) {
        jdbc.update("""
            UPDATE pessoa SET foto_path = ?
            WHERE cpf = (SELECT cpf FROM aluno WHERE matricula = ?)
            """, fotoPath, matricula);
    }

    public void completarPeriodo(long matricula) {
        jdbc.update("""
            UPDATE aluno SET periodo_ativo = periodo_ativo + 1
            WHERE matricula = ?
            """, matricula);
    }

    // ── DELETE ──────────────────────────────────────────────────

    public boolean deletar(long matricula) {
        // Cascata manual: remove inscrições, depois aluno, depois pessoa
        jdbc.update("DELETE FROM inscricao WHERE matricula = ?", matricula);
        long cpf = jdbc.queryForObject(
            "SELECT cpf FROM aluno WHERE matricula = ?", Long.class, matricula);
        int rows = jdbc.update("DELETE FROM aluno WHERE matricula = ?", matricula);
        jdbc.update("DELETE FROM pessoa WHERE cpf = ? AND tipo = 'ALUNO'", cpf);
        return rows > 0;
    }

    // ── CPF já existe? ──────────────────────────────────────────

    public boolean cpfExiste(long cpf) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM aluno WHERE cpf = ?", Integer.class, cpf);
        return count != null && count > 0;
    }
}
