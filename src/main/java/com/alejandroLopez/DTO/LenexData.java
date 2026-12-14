package com.alejandroLopez.DTO;

import java.util.List;

public class LenexData {

    private MeetInfo meet;
    private List<Athlete> athletes;
    private List<Event> events;
    private List<Result> results;
    private List<Club> clubs;

    // =========================
    // GETTERS & SETTERS
    // =========================

    public MeetInfo getMeet() {
        return meet;
    }

    public void setMeet(MeetInfo meet) {
        this.meet = meet;
    }

    public List<Athlete> getAthletes() {
        return athletes;
    }

    public void setAthletes(List<Athlete> athletes) {
        this.athletes = athletes;
    }

    public List<Event> getEvents() {
        return events;
    }

    public void setEvents(List<Event> events) {
        this.events = events;
    }

    public List<Result> getResults() {
        return results;
    }

    public void setResults(List<Result> results) {
        this.results = results;
    }

    public List<Club> getClubs() {
        return clubs;
    }

    public void setClubs(List<Club> clubs) {
        this.clubs = clubs;
    }

    // =====================================================
    // INNER CLASSES
    // =====================================================

    /* =========================
       MEET
    ========================= */
    public static class MeetInfo {
        public String name;
        public String city;
        public String nation;
        public String start;
        public String end;

        // Pool
        public String poolType;   // SCM / LCM
        public String poolLength; // 25 / 50
    }

    /* =========================
       ATHLETE
    ========================= */
    public static class Athlete {
        public String athleteId;
        public String firstname;
        public String lastname;
        public String birthdate;
        public String gender;
        public String clubId;
    }

    /* =========================
       CLUB
    ========================= */
    public static class Club {
        public String clubId;
        public String name;
    }

    /* =========================
       EVENT
    ========================= */
    public static class Event {
        public String eventId;
        public String distance;
        public String stroke;
        public String gender;
        public String round;
    }

    /* =========================
       RESULT
    ========================= */
    public static class Result {

        public String resultId;
        public String athleteId;
        public String eventId;

        public String time;
        public String lane;
        public String heat;
        public String rank;

        public boolean dsq;        // 🔴 descalificado
        public String entryCourse; // SCM / LCM

        // 🔥 NUEVO → parciales
        public List<ResultSplit> splits;
    }

    /* =========================
       RESULT SPLIT (PARCIAL)
    ========================= */
    public static class ResultSplit {
        public String distance; // 50, 100, 150
        public String time;     // 00:00:42.59
    }
}
