package com.alejandroLopez.DTO;

import com.alejandroLopez.model.PruebaExcel;

import java.time.LocalDate;
import java.util.List;

public class NadadorCompeticionDTO {

    private Long id;
    private String nombre;
    private String sexo;
    private LocalDate fechaNacimiento;
    private String tipoLicencia;

    private boolean participa;
    private List<PruebaExcel> pruebas;

    public NadadorCompeticionDTO(
            Long id,
            String nombre,
            String sexo,
            LocalDate fechaNacimiento,
            String tipoLicencia,
            boolean participa,
            List<PruebaExcel> pruebas
    ) {
        this.id = id;
        this.nombre = nombre;
        this.sexo = sexo;
        this.fechaNacimiento = fechaNacimiento;
        this.tipoLicencia = tipoLicencia;
        this.participa = participa;
        this.pruebas = pruebas;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getSexo() { return sexo; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public String getTipoLicencia() { return tipoLicencia; }
    public boolean isParticipa() { return participa; }
    public List<PruebaExcel> getPruebas() { return pruebas; }
}
