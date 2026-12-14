package com.alejandroLopez.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "nadador_prueba_excel")
public class NadadorPruebaExcel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nadador_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private NadadorExcel nadador;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prueba_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private PruebaExcel prueba;

    @Column(nullable = true)
    private Boolean participa;

    public NadadorPruebaExcel() {}

    public NadadorPruebaExcel(NadadorExcel nadador, PruebaExcel prueba, Boolean participa) {
        this.nadador = nadador;
        this.prueba = prueba;
        this.participa = participa;
    }

    public NadadorPruebaExcel(Long id, NadadorExcel nadador, PruebaExcel prueba, Boolean participa) {
        this.id = id;
        this.nadador = nadador;
        this.prueba = prueba;
        this.participa = participa;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public NadadorExcel getNadador() { return nadador; }
    public void setNadador(NadadorExcel nadador) { this.nadador = nadador; }

    public PruebaExcel getPrueba() { return prueba; }
    public void setPrueba(PruebaExcel prueba) { this.prueba = prueba; }

    public Boolean getParticipa() { return participa; }
    public void setParticipa(Boolean participa) { this.participa = participa; }
}
