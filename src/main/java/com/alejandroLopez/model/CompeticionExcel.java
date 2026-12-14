package com.alejandroLopez.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "competicion_excel")
public class CompeticionExcel {

    /* =========================
       ATRIBUTOS
    ========================== */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    private LocalDate fecha;

    @OneToMany(
            mappedBy = "competicion",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<NadadorCompeticionExcel> nadadores;

    /* =========================
       CONSTRUCTORES
    ========================== */

    // Constructor vacío (OBLIGATORIO para JPA)
    public CompeticionExcel() {
    }

    // Constructor con campos básicos
    public CompeticionExcel(String nombre, LocalDate fecha) {
        this.nombre = nombre;
        this.fecha = fecha;
    }

    // Constructor completo
    public CompeticionExcel(Long id, String nombre, LocalDate fecha,
                            List<NadadorCompeticionExcel> nadadores) {
        this.id = id;
        this.nombre = nombre;
        this.fecha = fecha;
        this.nadadores = nadadores;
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

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public List<NadadorCompeticionExcel> getNadadores() {
        return nadadores;
    }

    public void setNadadores(List<NadadorCompeticionExcel> nadadores) {
        this.nadadores = nadadores;
    }
}
