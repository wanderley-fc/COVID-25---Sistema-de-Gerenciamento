package Entities;

import java.time.LocalDate;

public class PacienteEntity {
    private int id;
    private String nome;
    private String cpf;
    private LocalDate dataNascimento;
    private String estado;
    private String cidade;
    private LocalDate dataCadastro;

    public PacienteEntity() {}

    public PacienteEntity(int id, String nome, String cpf, LocalDate dataNascimento, 
                    String estado, String cidade, LocalDate dataCadastro) 
    {
        this.id = id; 
        this.nome = nome;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
        this.estado = estado;
        this.cidade = cidade;
        this.dataCadastro = dataCadastro;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public String getEstado() {
        return estado;
    }

    public String getCidade() {
        return cidade;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public void setDataCadastro(LocalDate dataCadastro) {
        this.dataCadastro = dataCadastro;
    }
}