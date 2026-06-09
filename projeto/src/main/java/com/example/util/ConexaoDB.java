package com.example.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

/**
 * Utilitário de inicialização do banco.
 * Cria todas as tabelas (DDL) na primeira execução, se ainda não existirem.
 * Usa JdbcTemplate do Spring — sem precisar gerenciar Connection manualmente.
 */
@Component
public class ConexaoDB {

    @Autowired
    private JdbcTemplate jdbc;

    @PostConstruct
    public void inicializarBanco() {

        // Tabela pessoa (superclasse mapeada no banco)
        jdbc.execute("""
            CREATE TABLE IF NOT EXISTS pessoa (
                cpf        BIGINT       PRIMARY KEY,
                nome       VARCHAR(120) NOT NULL,
                endereco   VARCHAR(200) NOT NULL,
                foto_path  VARCHAR(300),
                email      VARCHAR(120) NOT NULL UNIQUE,
                senha      VARCHAR(120) NOT NULL,
                tipo       VARCHAR(20)  NOT NULL   -- 'ALUNO' ou 'PROFESSOR'
            )
            """);

        // Tabela aluno
        jdbc.execute("""
            CREATE TABLE IF NOT EXISTS aluno (
                matricula     BIGINT  PRIMARY KEY,
                cpf           BIGINT  NOT NULL REFERENCES pessoa(cpf),
                periodo_ativo INT     NOT NULL DEFAULT 1
            )
            """);

        // Tabela professor
        jdbc.execute("""
            CREATE TABLE IF NOT EXISTS professor (
                id      BIGINT         PRIMARY KEY,
                cpf     BIGINT         NOT NULL REFERENCES pessoa(cpf),
                salario NUMERIC(10,2)  NOT NULL DEFAULT 0
            )
            """);

        // Tabela materia
        jdbc.execute("""
            CREATE TABLE IF NOT EXISTS materia (
                codigo     BIGINT       PRIMARY KEY,
                nome       VARCHAR(120) NOT NULL,
                ementa     TEXT         NOT NULL
            )
            """);

        // Tabela turma
        jdbc.execute("""
            CREATE TABLE IF NOT EXISTS turma (
                codigo           BIGINT  PRIMARY KEY,
                codigo_materia   BIGINT  NOT NULL REFERENCES materia(codigo),
                capacidade       INT     NOT NULL DEFAULT 30
            )
            """);

        // Tabela inscricao (Aluno <-> Turma, com notas)
        jdbc.execute("""
            CREATE TABLE IF NOT EXISTS inscricao (
                id          SERIAL         PRIMARY KEY,
                matricula   BIGINT         NOT NULL REFERENCES aluno(matricula),
                cod_turma   BIGINT         NOT NULL REFERENCES turma(codigo),
                data_inscr  DATE           NOT NULL DEFAULT CURRENT_DATE,
                faltas      INT            NOT NULL DEFAULT 0,
                nota1       NUMERIC(4,2)   DEFAULT 0,
                nota2       NUMERIC(4,2)   DEFAULT 0,
                nota3       NUMERIC(4,2)   DEFAULT 0,
                peso1       NUMERIC(4,2)   DEFAULT 1,
                peso2       NUMERIC(4,2)   DEFAULT 1,
                peso3       NUMERIC(4,2)   DEFAULT 1,
                UNIQUE(matricula, cod_turma)
            )
            """);

        // Tabela requisicao (Professor <-> Turma)
        jdbc.execute("""
            CREATE TABLE IF NOT EXISTS requisicao (
                id          SERIAL  PRIMARY KEY,
                id_prof     BIGINT  NOT NULL REFERENCES professor(id),
                cod_turma   BIGINT  NOT NULL REFERENCES turma(codigo),
                data_req    DATE    NOT NULL DEFAULT CURRENT_DATE,
                UNIQUE(id_prof, cod_turma)
            )
            """);

        // Sequência para matrícula automática (ano + 4 dígitos)
        jdbc.execute("""
            CREATE SEQUENCE IF NOT EXISTS seq_matricula
                START WITH 1 INCREMENT BY 1 NO CYCLE
            """);

        System.out.println("[ConexaoDB] Tabelas verificadas/criadas com sucesso.");
    }
}
