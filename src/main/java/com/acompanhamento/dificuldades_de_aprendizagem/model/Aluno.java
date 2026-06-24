package com.acompanhamento.dificuldades_de_aprendizagem.model;



import jakarta.persistence.*;

@Entity
public class Aluno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String turma;

    @Lob
    @Column(columnDefinition = "CLOB")
    private String foto; // Armazenará o Base64 da imagem

    @Column(columnDefinition = "TEXT")
    private String relato;

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getTurma() { return turma; }
    public void setTurma(String turma) { this.turma = turma; }
    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }
    public String getRelato() { return relato; }
    public void setRelato(String relato) { this.relato = relato; }
}