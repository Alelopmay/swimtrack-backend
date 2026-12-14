package com.alejandroLopez.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;

@Entity
@Table(name = "prueba_excel")
public class PruebaExcel {

    /* =========================
       ATRIBUTOS
    ========================== */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @OneToMany(
            mappedBy = "prueba",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @JsonIgnore
    private List<NadadorPruebaExcel> nadadores;

    /* =========================
       CONSTRUCTORES
    ========================== */

    // Constructor vacío (JPA)
    public PruebaExcel() {
    }

    // Constructor básico
    public PruebaExcel(String nombre) {
        this.nombre = nombre;
    }

    // Constructor completo
    public PruebaExcel(Long id, String nombre, List<NadadorPruebaExcel> nadadores) {
        this.id = id;
        this.nombre = nombre;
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

    public List<NadadorPruebaExcel> getNadadores() {
        return nadadores;
    }

    public void setNadadores(List<NadadorPruebaExcel> nadadores) {
        this.nadadores = nadadores;
    }
}
