package com.samuel.helpdesk.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity // Avisa o Spring: "Crie uma tabela no banco de dados baseada nessa classe"
@Table(name = "tickets") // Define que o nome da tabela será "tickets"
public class Ticket {

    private String solicitante;
    private String atendente;
    private Integer avaliacao;

    @Id // Marca esse atributo como a Chave Primária (PK) da tabela
    @GeneratedValue(strategy = GenerationType.IDENTITY) // O banco gera o número sozinho (1, 2, 3...)
    private Long id;

    @NotBlank(message = "O título é obrigatório") // Segurança: barra se vier vazio ou só espaços
    private String titulo;

    @NotBlank(message = "A descrição é obrigatória")
    @Column(columnDefinition = "TEXT") // Permite textos grandes no banco (mais de 255 letras)
    private String descricao;

    // Os 3 campos abaixo começarão vazios e a IA vai preencher para a gente depois:
    private String categoria;        // categoria do problema"
    private String prioridade;       // "BAIXA", "MEDIA", "ALTA"

    @Column(columnDefinition = "TEXT")
    private String sugestaoUsuario; // solução que a IA vai sugerir para o usuario
    @Column(columnDefinition = "TEXT")
    private String sugestaoSuporte; // mesma coisa so que pro suporte

    private String status = "ABERTO"; // Todo chamado nasce com status "ABERTO"

    private LocalDateTime dataCriacao = LocalDateTime.now();// Pega a data e hora exata da criação

    // Construtor vazio: o Spring exige isso para conseguir montar os objetos vindos do banco
    public Ticket() {
    }

    // getters e setters

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setTitulo(String t) {
        this.titulo = t;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setDescricao(String d) {
        this.descricao = d;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setCategoria(String c) {
        this.categoria = c;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setPrioridade(String p) {
        this.prioridade = p;
    }

    public String getPrioridade() {
        return prioridade;
    }

    public void setSugestaoUsuario(String sU) {
        this.sugestaoUsuario = sU;
    }

    public String getSugestaoUsuario() {
        return sugestaoUsuario;
    }

    public void setSugestaoSuporte(String sS) {
        this.sugestaoSuporte = sS;
    }

    public String getSugestaoSuporte() {
        return sugestaoSuporte;
    }

    public void setStatus(String t) {
        this.status = t;
    }

    public String getStatus() {
        return status;
    }

    public void setDataCriacao(LocalDateTime dc) {
        this.dataCriacao = dc;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setAtendente(String a) {
        this.atendente = a;
    }

    public String getAtendente() {
        return atendente;
    }

    public void setSolicitante(String s) {
        this.solicitante = s;
    }

    public String getSolicitante(){
        return solicitante;
}

    public void setAvaliacao(Integer av){
        this.avaliacao = av;
    }

    public Integer getAvaliacao(){
        return avaliacao;
    }
}