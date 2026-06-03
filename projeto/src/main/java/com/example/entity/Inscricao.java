package com.example.entity;
import java.time.LocalDate;

//Inscricao de uma aluno em uma turma
//Usada para impedir relacao n por n com as turmas e os alunos
public class Inscricao {
    long id_turma;
    long mat_aluno;
    int faltas;
    float media;
    float[] notas;
    float[] pesos;
    LocalDate data;

    //Construtor automaticamente registra o Aluno e a Turma
    public Inscricao(Turma turma, Aluno aluno, LocalDate data){
        this.id_turma = turma.getCodigo();
        this.mat_aluno = aluno.getMatricula();
        this.data = data;
        this.faltas = 0;
        this.media = 0.0f;
        this.notas = new float[3];
        this.pesos = new float[]{1.0f, 1.0f, 1.0f}; // Pesos padrão iguais
        turma.addAluno(this);
        aluno.addTurma(this);
    }

    //Getters
    public long getID(){
        return id_turma;
    }

    public long getMatricula(){
        return mat_aluno;
    }

    public float getMedia(){
        return media;
    }

    public float[] getNotas(){
        return notas;
    }

    public float[] getPesos(){
        return pesos;
    }

    public int getFaltas(){
        return faltas;
    }

    public LocalDate getData(){
        return data;
    }

    //Marca faltas
    public void marcarFalta(int new_faltas){
        faltas += new_faltas;
    }

    //Operacoes com as notas

    public void atualizarMedia(){
        float soma = 0.0f;
        float somaPesos = 0.0f;
        for (int i = 0; i < notas.length; i++){
            float peso = (pesos != null && i < pesos.length) ? pesos[i] : 1.0f;
            soma += notas[i] * peso;
            somaPesos += peso;
        }
        media = (somaPesos > 0) ? (soma / somaPesos) : 0.0f;
    }

    //Getters e Setters da Nota baseados na Unidade
    //Unidade = Indice + 1
    public void setNota(float new_nota, int unidade){
        notas[unidade - 1] = new_nota;
    }

    public float getNota(int unidade){
        return notas[unidade - 1];
    }

    public void setPesos(float[] pesos){
        this.pesos = pesos;
    }

    

}
