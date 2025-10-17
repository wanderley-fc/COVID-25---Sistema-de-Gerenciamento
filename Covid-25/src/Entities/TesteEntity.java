package Entities;

import java.time.LocalDate;

public class TesteEntity {
    private int id;
    private LocalDate dataTeste;
    private Boolean resultado;
    private int pacienteId;

    public TesteEntity() {}

    public TesteEntity(int id, LocalDate dataTeste, Boolean resultado, int pacienteId) {
        this.id = id;
        this.dataTeste = dataTeste;
        this.resultado = resultado;
        this.pacienteId = pacienteId;
    }

    public int getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(int pacienteId) {
        this.pacienteId = pacienteId;
    }

    public LocalDate getDataTeste() {
        return dataTeste;
    }

    public void setDataTeste(LocalDate dataTeste) {
        this.dataTeste = dataTeste;
    }

    public Boolean getResultado() {
        return resultado;
    }

    public void setResultado(Boolean resultado) {
        this.resultado = resultado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

}