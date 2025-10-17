package Models;

public class PieChartModel {
    private int obitos;
    private int naoTestados;
    private int testadosPositivo;
    private int testadosNegativo;

    public PieChartModel() { }
    
    public PieChartModel(int obitos, int naoTestados, int testadosPositivo, int testadosNegativo) {
        this.obitos = obitos;
        this.naoTestados = naoTestados;
        this.testadosPositivo = testadosPositivo;
        this.testadosNegativo = testadosNegativo;
    }

    public int getObitos() {
        return obitos;
    }

    public void setObitos(int obitos) {
        this.obitos = obitos;
    }

    public int getNaoTestados() {
        return naoTestados;
    }

    public void setNaoTestados(int naoTestados) {
        this.naoTestados = naoTestados;
    }

    public int getTestadosPositivo() {
        return testadosPositivo;
    }

    public void setTestadosPositivo(int testadosPositivo) {
        this.testadosPositivo = testadosPositivo;
    }

    public int getTestadosNegativo() {
        return testadosNegativo;
    }

    public void setTestadosNegativo(int testadosNegativo) {
        this.testadosNegativo = testadosNegativo;
    }
}