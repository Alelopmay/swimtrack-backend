package com.alejandroLopez.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "nadador_competicion_excel")
public class NadadorCompeticionExcel {

    /* =========================
       ATRIBUTOS
    ========================== */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "nadador_id", nullable = false)
    @JsonIgnoreProperties({"competiciones", "pruebas", "hibernateLazyInitializer", "handler"})
    private NadadorExcel nadador;

    @ManyToOne(optional = false)
    @JoinColumn(name = "competicion_id", nullable = false)
    @JsonIgnoreProperties({"nadadores", "hibernateLazyInitializer", "handler"})
    private CompeticionExcel competicion;

    @Column(nullable = true)
    private Boolean participa;

    /* =========================
       CONSTRUCTORES
    ========================== */

    // Constructor vacío (JPA)
    public NadadorCompeticionExcel() {
    }

    // Constructor básico
    public NadadorCompeticionExcel(NadadorExcel nadador,
                                   CompeticionExcel competicion,
                                   Boolean participa) {
        this.nadador = nadador;
        this.competicion = competicion;
        this.participa = participa;
    }

    // Constructor completo
    public NadadorCompeticionExcel(Long id,
                                   NadadorExcel nadador,
                                   CompeticionExcel competicion,
                                   Boolean participa) {
        this.id = id;
        this.nadador = nadador;
        this.competicion = competicion;
        this.participa = participa;
    }

    /* =========================
       GETTERS Y SETTERS
    ========================== */

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public NadadorExcel getNadador() {
        return nadador;
    }

    public void setNadador(NadadorExcel nadador) {
        this.nadador = nadador;
    }

    public CompeticionExcel getCompeticion() {
        return competicion;
    }

    public void setCompeticion(CompeticionExcel competicion) {
        this.competicion = competicion;
    }

    public Boolean getParticipa() {
        return participa;
    }

    public void setParticipa(Boolean participa) {
        this.participa = participa;
    }
}
