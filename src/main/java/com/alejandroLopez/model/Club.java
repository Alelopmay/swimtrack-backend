package com.alejandroLopez.model;

import jakarta.persistence.*;

@Entity
@Table(name = "clubs")
public class Club {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    @Column(unique = true)
    private String externalId;


    // ---------- CONSTRUCTOR ----------
    public Club() {}

    public Club(String name, String externalId) {
        this.name = name;
        this.externalId = externalId;
    }

    // ---------- GETTERS & SETTERS ----------
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }


    // ---------- TO STRING ----------
    @Override
    public String toString() {
        return "Club{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", externalId='" + externalId + '\'' +
                '}';
    }
}
