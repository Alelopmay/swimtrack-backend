package com.alejandroLopez.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "results")
public class Result {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String time;
    private String heat;
    private String lane;
    private String rank;
    private boolean dsq;

    /**
     * externalId corresponde al resultId del LENEX
     */
    private String externalId;

    /**
     * entryCourse (SCM / LCM / etc.)
     */
    private String entryCourse;

    @ManyToOne
    private Swimmer swimmer;

    @ManyToOne
    private Event event;

    /* =========================
       SPLITS
    ========================== */
    @OneToMany(
            mappedBy = "result",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<ResultSplit> splits = new ArrayList<>();

    /* =========================
       CONSTRUCTORS
    ========================== */
    public Result() {}

    public Result(String time, String heat, String lane, String rank,
                  boolean dsq, String externalId, String entryCourse,
                  Swimmer swimmer, Event event) {
        this.time = time;
        this.heat = heat;
        this.lane = lane;
        this.rank = rank;
        this.dsq = dsq;
        this.externalId = externalId;
        this.entryCourse = entryCourse;
        this.swimmer = swimmer;
        this.event = event;
    }

    /* =========================
       GETTERS & SETTERS
    ========================== */
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getTime() { return time; }

    public void setTime(String time) { this.time = time; }

    public String getHeat() { return heat; }

    public void setHeat(String heat) { this.heat = heat; }

    public String getLane() { return lane; }

    public void setLane(String lane) { this.lane = lane; }

    public String getRank() { return rank; }

    public void setRank(String rank) { this.rank = rank; }

    public boolean isDsq() { return dsq; }

    public void setDsq(boolean dsq) { this.dsq = dsq; }

    public String getExternalId() { return externalId; }

    public void setExternalId(String externalId) { this.externalId = externalId; }

    public String getEntryCourse() { return entryCourse; }

    public void setEntryCourse(String entryCourse) { this.entryCourse = entryCourse; }

    public Swimmer getSwimmer() { return swimmer; }

    public void setSwimmer(Swimmer swimmer) { this.swimmer = swimmer; }

    public Event getEvent() { return event; }

    public void setEvent(Event event) { this.event = event; }

    public List<ResultSplit> getSplits() { return splits; }

    public void setSplits(List<ResultSplit> splits) {
        this.splits.clear();
        if (splits != null) {
            splits.forEach(this::addSplit);
        }
    }

    /* =========================
       HELPERS
    ========================== */
    public void addSplit(ResultSplit split) {
        split.setResult(this);
        this.splits.add(split);
    }

    public void removeSplit(ResultSplit split) {
        split.setResult(null);
        this.splits.remove(split);
    }

    /* =========================
       TO STRING
    ========================== */
    @Override
    public String toString() {
        return "Result{" +
                "id=" + id +
                ", time='" + time + '\'' +
                ", heat='" + heat + '\'' +
                ", lane='" + lane + '\'' +
                ", rank='" + rank + '\'' +
                ", dsq=" + dsq +
                ", externalId='" + externalId + '\'' +
                ", entryCourse='" + entryCourse + '\'' +
                ", swimmer=" + (swimmer != null ? swimmer.getLastname() : "null") +
                ", event=" + (event != null ? event.getExternalId() : "null") +
                ", splits=" + splits.size() +
                '}';
    }
}
