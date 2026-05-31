package com.example.entity;

public class Materia {
    long codigo;
    String nome;
    //Ementa representada por um documento 
    String ementa_path;
    
    public Materia(long codigo, String nome, String ementa_path){
        this.codigo = codigo;
        this.nome = nome;
        this.ementa_path = ementa_path;
    }

    //Getters
    public long getCodigo(){
        return codigo;
    }

    public String getNome(){
        return nome;
    }

    public String getEmenta(){
        return ementa_path;
    }
}
