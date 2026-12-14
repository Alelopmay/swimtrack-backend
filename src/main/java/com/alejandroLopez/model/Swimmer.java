package com.alejandroLopez.model;

import jakarta.persistence.*;

@Entity
@Table(name = "swimmers")
public class Swimmer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstname;
    private String lastname;
    private String birthdate;
    private String gender;
    private String externalId; // athleteId del LENEX

    @ManyToOne
    private Club club;

    // ---------- CONSTRUCTOR ----------
    public Swimmer() {}

    public Swimmer(String firstname, String lastname, String birthdate, String gender, String externalId, Club club) {
        this.firstname = firstname;
        this.lastname = lastname;
        this.birthdate = birthdate;
        this.gender = gender;
        this.externalId = externalId;
        this.club = club;
    }

    // ---------- GETTERS & SETTERS ----------
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getFirstname() { return firstname; }

    public void setFirstname(String firstname) { this.firstname = firstname; }

    public String getLastname() { return lastname; }

    public void setLastname(String lastname) { this.lastname = lastname; }

    public String getBirthdate() { return birthdate; }

    public void setBirthdate(String birthdate) { this.birthdate = birthdate; }

    public String getGender() { return gender; }

    public void setGender(String gender) { this.gender = gender; }

    public String getExternalId() { return externalId; }

    public void setExternalId(String externalId) { this.externalId = externalId; }

    public Club getClub() { return club; }

    public void setClub(Club club) { this.club = club; }

    // ---------- TO STRING ----------
    @Override
    public String toString() {
        return "Swimmer{" +
                "id=" + id +
                ", firstname='" + firstname + '\'' +
                ", lastname='" + lastname + '\'' +
                ", birthdate='" + birthdate + '\'' +
                ", gender='" + gender + '\'' +
                ", externalId='" + externalId + '\'' +
                ", club=" + (club != null ? club.getName() : "null") +
                '}';
    }
}
