package com.alejandroLopez.model;

import jakarta.persistence.*;

@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String stroke;
    private String distance;
    private String gender;
    private String round;
    private String externalId;

    @ManyToOne
    private Meet meet;

    // ---------- CONSTRUCTOR ----------
    public Event() {}

    public Event(String stroke, String distance, String gender, String round, String externalId, Meet meet) {
        this.stroke = stroke;
        this.distance = distance;
        this.gender = gender;
        this.round = round;
        this.externalId = externalId;
        this.meet = meet;
    }

    // ---------- GETTERS & SETTERS ----------
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getStroke() { return stroke; }

    public void setStroke(String stroke) { this.stroke = stroke; }

    public String getDistance() { return distance; }

    public void setDistance(String distance) { this.distance = distance; }

    public String getGender() { return gender; }

    public void setGender(String gender) { this.gender = gender; }

    public String getRound() { return round; }

    public void setRound(String round) { this.round = round; }

    public String getExternalId() { return externalId; }

    public void setExternalId(String externalId) { this.externalId = externalId; }

    public Meet getMeet() { return meet; }

    public void setMeet(Meet meet) { this.meet = meet; }

    // ---------- TO STRING ----------
    @Override
    public String toString() {
        return "Event{" +
                "id=" + id +
                ", stroke='" + stroke + '\'' +
                ", distance='" + distance + '\'' +
                ", gender='" + gender + '\'' +
                ", round='" + round + '\'' +
                ", externalId='" + externalId + '\'' +
                ", meet=" + (meet != null ? meet.getName() : "null") +
                '}';
    }
}
