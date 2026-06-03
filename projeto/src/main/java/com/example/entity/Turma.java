package com.example.entity;
import java.util.ArrayList;

//Classe que representa uma turma de uma disciplina
public class Turma {
    long codigo;
    Materia disciplina;
    //Numero Maximo de alunos que podem se inscrever nessa turma
    int capacidade;
    //Professores
    ArrayList<Requisicao> docentes;
    //Alunos
    ArrayList<Inscricao> discentes;
    
    public Turma(long codigo, Materia disciplina, int capacidade){
        this.codigo = codigo;
        this.disciplina = disciplina;
        this.capacidade = capacidade;
        docentes = new ArrayList<Requisicao>();
        discentes = new ArrayList<Inscricao>();
    }

    //Getters e Setters
    public long getCodigo(){
        return codigo;
    }

    public Materia getDisciplina(){
        return disciplina;
    }

    public int getCapacidade(){
        return capacidade;
    }


    //Operacoes com discentes e docentes
    public void addProf(Requisicao prof){
        docentes.add(prof);
    }

    //Usamos tratamento de excecao para impedir que um aluno entre em uma turma cheia
    public void addAluno(Inscricao aluno) throws ArrayIndexOutOfBoundsException{
        if (discentes.size() >= capacidade){
            throw new ArrayIndexOutOfBoundsException("Turma Cheia");
        }else{
            discentes.add(aluno);
        }
    }

}
