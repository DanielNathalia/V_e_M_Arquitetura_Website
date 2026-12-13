package com.vaomateria.model;

import java.time.LocalDateTime;

public class Feedback {
    private int id;
    private String nome;
    private String email;
    private String mensagem;
    private String status;
    private LocalDateTime dataEnvio;

    /** Construtor padrão necessário para desserialização JSON. */
    public Feedback() { }

    public Feedback(String nome, String email, String mensagem) {
        this.nome = nome;
        this.email = email;
        this.mensagem = mensagem;
        this.status = "pendente";
        this.dataEnvio = LocalDateTime.now();
    }

    public Feedback(int id, String nome, String email, String mensagem, String status, LocalDateTime dataEnvio) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.mensagem = mensagem;
        this.status = status;
        this.dataEnvio = dataEnvio;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getDataEnvio() { return dataEnvio; }
    public void setDataEnvio(LocalDateTime dataEnvio) { this.dataEnvio = dataEnvio; }
}
