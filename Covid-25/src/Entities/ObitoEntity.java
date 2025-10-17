package Entities;

import java.time.LocalDate;

public class ObitoEntity {
    private int id;
    private LocalDate dataObito;
    private int pacienteId;  

    public ObitoEntity() {}

    public ObitoEntity(int id, LocalDate dataObito, int pacienteId) {
        this.id = id;
        this.dataObito = dataObito;
        this.pacienteId = pacienteId;
    }

    // Getters e Setters
    public int getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(int pacienteId) {
        this.pacienteId = pacienteId;
    }

    public LocalDate getDataObito() {
        return dataObito;
    }

    public void setDataObito(LocalDate dataObito) {
        this.dataObito = dataObito;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


}