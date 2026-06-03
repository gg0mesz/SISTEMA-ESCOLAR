package com.example.entity;
import java.util.ArrayList;


public class Professor extends Pessoa{
    //Id Unico
    long id;
    float salario;
    ArrayList<Requisicao> t_mestradas;

    //Construtor
    public Professor(String nome, int cpf, String endereco, String foto_path, String email, String senha, long id, float salario){
        super(nome, cpf, endereco, foto_path, email, senha);
        this.id = id;
        this.salario = salario;
        this.t_mestradas = new ArrayList<Requisicao>();
    }

    //Getters e Setters
    public long getId(){
        return id;
    }

    public float getSalario(){
        return salario;
    }

    public void setSalario(long new_salario){
        salario = new_salario;
    }

    public ArrayList<Requisicao> getTurmas(){
        return t_mestradas;
    }

    //Adiciona uma turma
    public void AddTurma(Requisicao nova_turma){
        t_mestradas.add(nova_turma);
    }


}
