package com.example.entity;
import java.time.LocalDate;

//Classe que serve de intermediario entre um professor e as turmas
//Usada para impedir uma relacao N por N entre o professor e as turmas
public class Requisicao {
    long id_turma;
    long id_prof;
    LocalDate data;

    //Construtor registra o professor para a turma automaticamente
    public Requisicao(Turma turma, Professor professor, LocalDate data){
        this.id_turma = turma.getCodigo();
        this.id_prof = professor.getId();
        this.data = data;
        professor.AddTurma(this);
        turma.addProf(this);
    }

    public long getIDProf(){
        return id_prof;
    }

    public long getIDTurma(){
        return id_turma;
    }

    public LocalDate data(){
        return data;
    }
    
}
