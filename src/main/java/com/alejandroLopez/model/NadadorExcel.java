package com.alejandroLopez.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "nadador_excel")
public class NadadorExcel {

    /* =========================
       ATRIBUTOS
    ========================== */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false, length = 1)
    private String sexo; // M / F

    private String tipoLicencia;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    /* =========================
       RELACIONES
    ========================== */

    @OneToMany(mappedBy = "nadador", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<NadadorPruebaExcel> pruebas;

    @OneToMany(mappedBy = "nadador", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<NadadorCompeticionExcel> competiciones;

    /* =========================
       CONSTRUCTORES
    ========================== */

    // Constructor vacío (JPA)
    public NadadorExcel() {
    }

    // Constructor básico
    public NadadorExcel(String nombre, String sexo, String tipoLicencia, LocalDate fechaNacimiento) {
        this.nombre = nombre;
        this.sexo = sexo;
        this.tipoLicencia = tipoLicencia;
        this.fechaNacimiento = fechaNacimiento;
    }

    // Constructor completo
    public NadadorExcel(Long id,
                        String nombre,
                        String sexo,
                        String tipoLicencia,
                        LocalDate fechaNacimiento,
                        List<NadadorPruebaExcel> pruebas,
                        List<NadadorCompeticionExcel> competiciones) {
        this.id = id;
        this.nombre = nombre;
        this.sexo = sexo;
        this.tipoLicencia = tipoLicencia;
        this.fechaNacimiento = fechaNacimiento;
        this.pruebas = pruebas;
        this.competiciones = competiciones;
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

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getTipoLicencia() {
        return tipoLicencia;
    }

    public void setTipoLicencia(String tipoLicencia) {
        this.tipoLicencia = tipoLicencia;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public List<NadadorPruebaExcel> getPruebas() {
        return pruebas;
    }

    public void setPruebas(List<NadadorPruebaExcel> pruebas) {
        this.pruebas = pruebas;
    }

    public List<NadadorCompeticionExcel> getCompeticiones() {
        return competiciones;
    }

    public void setCompeticiones(List<NadadorCompeticionExcel> competiciones) {
        this.competiciones = competiciones;
    }
}
