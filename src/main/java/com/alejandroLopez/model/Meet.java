package com.alejandroLopez.model;

import jakarta.persistence.*;

@Entity
@Table(name = "meet")
public class Meet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String city;
    private String nation;

    private String startDate;
    private String endDate;

    // ⭐ poolType (almacena poolLength o poolType)
    private String poolType;

    public Meet() {}

    public Meet(String name, String city, String nation, String startDate, String endDate, String poolType) {
        this.name = name;
        this.city = city;
        this.nation = nation;
        this.startDate = startDate;
        this.endDate = endDate;
        this.poolType = poolType;
    }

    // GETTERS & SETTERS
    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getNation() { return nation; }
    public void setNation(String nation) { this.nation = nation; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public String getPoolType() { return poolType; }
    public void setPoolType(String poolType) { this.poolType = poolType; }

    @Override
    public String toString() {
        return "Meet{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", city='" + city + '\'' +
                ", nation='" + nation + '\'' +
                ", startDate='" + startDate + '\'' +
                ", endDate='" + endDate + '\'' +
                ", poolType='" + poolType + '\'' +
                '}';
    }
}
