package com.example.entity;
import java.util.ArrayList;

//Classe que representa o Aluno
public class Aluno extends Pessoa{
    long matricula;
    int periodo_ativo;
    //Array List bi-dimensional representa as turmas que o aluno esta inscrito por periodo
    ArrayList<ArrayList<Inscricao>> periodos;

    public Aluno(String nome, int cpf, String endereco, String foto_path, String email, String senha, long matricula){
        super(nome, cpf, endereco, foto_path, email, senha);
        this.matricula = matricula;
        this.periodo_ativo = 1;
        this.periodos = new ArrayList<ArrayList<Inscricao>>();
        //Criamos uma lista vazia em zero para nao haver erros com referencia nula
        periodos.add(new ArrayList<Inscricao>());
    }

    public int getPeriodoAtivo(){
        return periodo_ativo;
    }

    public long getMatricula(){
        return matricula;
    }

    public void addTurma(Inscricao turma){
        int indice = periodo_ativo - 1;
        periodos.get(indice).add(turma);
    }
    
    //Retorna uma lista de todas as materia em um periodo
    public ArrayList<Inscricao> getPeriodo(int index){
        return periodos.get(index);
    }

    //Avanca o periodo em que o aluno esta
    public void completarPeriodo(){
        periodo_ativo += 1;
        periodos.add(new ArrayList<Inscricao>());
    }

    
    
}
