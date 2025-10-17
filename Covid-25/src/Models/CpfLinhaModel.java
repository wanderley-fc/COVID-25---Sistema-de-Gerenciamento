package Models;

public class CpfLinhaModel {
    private String cpf;
    private int linha;

    public CpfLinhaModel() {}
    
    public CpfLinhaModel(String cpf, int linha) {
        this.cpf = cpf;
        this.linha = linha;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public int getLinha() {
        return linha;
    }

    public void setLinha(int linha) {
        this.linha = linha;
    }
    
}