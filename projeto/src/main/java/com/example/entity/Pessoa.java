package com.example.entity;

//Superclasse que possui funcoes comuns entre o professor e o aluno
public class Pessoa {
    //Atributos
    String nome;
    int cpf;
    String endereco;
    //Referencia para a foto de perfil
    String foto_path;

    //Construtor
    public Pessoa(String nome, int cpf, String endereco, String foto_path){
        this.nome = nome;
        this.cpf = cpf;
        this.endereco = endereco;
        this.foto_path = foto_path;
    }

    //Getters e Setters
    public String getNome(){
        return nome;
    }

    public int getCPF(){
        return cpf;
    }

    public String getEndereco(){
        return endereco;
    }

    public String getFoto(){
        return foto_path;
    }

    public void setNome(String new_nome){
        nome = new_nome;
    }

    public void setEndereco(String new_endereco){
        endereco = new_endereco;
    }

    public void setFoto(String new_foto){
        foto_path = new_foto;
    }

}
