-- ============================================================
--  Sistema Escolar — Script de criação do banco PostgreSQL
--  Execute: psql -U postgres -f banco.sql
-- ============================================================

CREATE DATABASE sistema_escolar;
\c sistema_escolar;

CREATE TABLE IF NOT EXISTS pessoa (
    cpf        BIGINT       PRIMARY KEY,
    nome       VARCHAR(120) NOT NULL,
    endereco   VARCHAR(200) NOT NULL,
    foto_path  VARCHAR(300),
    email      VARCHAR(120) NOT NULL UNIQUE,
    senha      VARCHAR(120) NOT NULL,
    tipo       VARCHAR(20)  NOT NULL   -- 'ALUNO' ou 'PROFESSOR'
);

CREATE TABLE IF NOT EXISTS aluno (
    matricula     BIGINT  PRIMARY KEY,
    cpf           BIGINT  NOT NULL REFERENCES pessoa(cpf),
    periodo_ativo INT     NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS professor (
    id      BIGINT         PRIMARY KEY,
    cpf     BIGINT         NOT NULL REFERENCES pessoa(cpf),
    salario NUMERIC(10,2)  NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS materia (
    codigo  BIGINT       PRIMARY KEY,
    nome    VARCHAR(120) NOT NULL,
    ementa  TEXT         NOT NULL
);

CREATE TABLE IF NOT EXISTS turma (
    codigo          BIGINT  PRIMARY KEY,
    codigo_materia  BIGINT  NOT NULL REFERENCES materia(codigo),
    capacidade      INT     NOT NULL DEFAULT 30
);

CREATE TABLE IF NOT EXISTS inscricao (
    id          SERIAL        PRIMARY KEY,
    matricula   BIGINT        NOT NULL REFERENCES aluno(matricula),
    cod_turma   BIGINT        NOT NULL REFERENCES turma(codigo),
    data_inscr  DATE          NOT NULL DEFAULT CURRENT_DATE,
    faltas      INT           NOT NULL DEFAULT 0,
    nota1       NUMERIC(4,2)  DEFAULT 0,
    nota2       NUMERIC(4,2)  DEFAULT 0,
    nota3       NUMERIC(4,2)  DEFAULT 0,
    peso1       NUMERIC(4,2)  DEFAULT 1,
    peso2       NUMERIC(4,2)  DEFAULT 1,
    peso3       NUMERIC(4,2)  DEFAULT 1,
    UNIQUE(matricula, cod_turma)
);

CREATE TABLE IF NOT EXISTS requisicao (
    id        SERIAL  PRIMARY KEY,
    id_prof   BIGINT  NOT NULL REFERENCES professor(id),
    cod_turma BIGINT  NOT NULL REFERENCES turma(codigo),
    data_req  DATE    NOT NULL DEFAULT CURRENT_DATE,
    UNIQUE(id_prof, cod_turma)
);

-- Sequência para geração automática de matrícula (ANO + 4 dígitos)
CREATE SEQUENCE IF NOT EXISTS seq_matricula
    START WITH 1 INCREMENT BY 1 NO CYCLE;

-- Dados de exemplo
INSERT INTO materia (codigo, nome, ementa) VALUES
  (101, 'Cálculo I',    'Limites, derivadas e integrais. Funções de uma variável real. Aplicações ao cálculo de áreas e volumes.'),
  (102, 'Algoritmos',   'Lógica de programação, estruturas de dados básicas, ordenação, busca e complexidade computacional.'),
  (103, 'Física Geral', 'Mecânica clássica, termodinâmica, óptica e eletromagnetismo. Experimentos laboratoriais.')
ON CONFLICT DO NOTHING;

INSERT INTO turma (codigo, codigo_materia, capacidade) VALUES
  (201, 101, 30),
  (202, 102, 25),
  (203, 103, 20)
ON CONFLICT DO NOTHING;
