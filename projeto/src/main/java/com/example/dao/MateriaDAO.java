package com.example.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.*;

/**
 * DAO de Matérias.
 */
@Repository
public class MateriaDAO {

    @Autowired
    private JdbcTemplate jdbc;

    public void inserir(long codigo, String nome, String ementa) {
        jdbc.update("INSERT INTO materia (codigo, nome, ementa) VALUES (?,?,?)",
            codigo, nome, ementa);
    }

    public List<Map<String, Object>> listarTodas() {
        return jdbc.queryForList("SELECT codigo, nome, ementa FROM materia ORDER BY nome");
    }

    public Optional<Map<String, Object>> buscarPorCodigo(long codigo) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "SELECT codigo, nome, ementa FROM materia WHERE codigo = ?", codigo);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    public boolean deletar(long codigo) {
        return jdbc.update("DELETE FROM materia WHERE codigo = ?", codigo) > 0;
    }

    public boolean codigoExiste(long codigo) {
        Integer c = jdbc.queryForObject(
            "SELECT COUNT(*) FROM materia WHERE codigo = ?", Integer.class, codigo);
        return c != null && c > 0;
    }
}
