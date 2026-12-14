package com.alejandroLopez.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "result_splits")
public class ResultSplit {

    /* =========================
       ATRIBUTOS
    ========================== */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Distancia del parcial (ej: 50, 100, 150)
     */
    @Column(nullable = false)
    private String distance;

    /**
     * Tiempo del parcial (ej: 00:00:42.59)
     */
    @Column(nullable = false)
    private String time;

    /**
     * Resultado al que pertenece este split
     */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "result_id", nullable = false)
    @JsonIgnore
    private Result result;

    /* =========================
       CONSTRUCTORES
    ========================== */

    // Constructor vacío (JPA)
    public ResultSplit() {
    }

    // Constructor básico
    public ResultSplit(String distance, String time, Result result) {
        this.distance = distance;
        this.time = time;
        this.result = result;
    }

    // Constructor completo
    public ResultSplit(Long id, String distance, String time, Result result) {
        this.id = id;
        this.distance = distance;
        this.time = time;
        this.result = result;
    }

    /* =========================
       GETTERS & SETTERS
    ========================== */

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public Result getResult() {
        return result;
    }

    public void setResult(Result result) {
        this.result = result;
    }

    /* =========================
       TO STRING
    ========================== */

    @Override
    public String toString() {
        return "ResultSplit{" +
                "id=" + id +
                ", distance='" + distance + '\'' +
                ", time='" + time + '\'' +
                '}';
    }
}
