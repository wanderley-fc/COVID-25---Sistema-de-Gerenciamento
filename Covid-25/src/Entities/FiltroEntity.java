package Entities;

public class FiltroEntity {
    private String nome;
    private String cpf;
    private Integer minIdade;
    private Integer maxIdade;
    private Integer ano;
    private Integer mes;
    private String status;

    public FiltroEntity(String nome, String cpf, Integer minIdade, Integer maxIdade, 
                       Integer ano, Integer mes, String status) {
        this.nome = nome;
        this.cpf = cpf;
        this.minIdade = minIdade;
        this.maxIdade = maxIdade;
        this.ano = ano;
        this.mes = mes;
        this.status = status;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public Integer getMinIdade() {
        return minIdade;
    }

    public void setMinIdade(Integer minIdade) {
        this.minIdade = minIdade;
    }

    public Integer getMaxIdade() {
        return maxIdade;
    }

    public void setMaxIdade(Integer maxIdade) {
        this.maxIdade = maxIdade;
    }

    public Integer getAno() {
        return ano;
    }

    public void setAno(Integer ano) {
        this.ano = ano;
    }

    public Integer getMes() {
        return mes;
    }

    public void setMes(Integer mes) {
        this.mes = mes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}