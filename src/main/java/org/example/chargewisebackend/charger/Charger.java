package org.example.chargewisebackend.charger;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "chargers")
public class Charger {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String location;
    private String connectorType;
    private Integer powerKw;
    private Double latitude;
    private Double longitude;

    protected Charger() {}

    public Charger(String name, String location, String connectorType, Integer powerKw) {
        this(name, location, connectorType, powerKw, null, null);
    }

    public Charger(String name, String location, String connectorType, Integer powerKw, Double latitude, Double longitude) {
        this.name = name;
        this.location = location;
        this.connectorType = connectorType;
        this.powerKw = powerKw;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getConnectorType() { return connectorType; }
    public Integer getPowerKw() { return powerKw; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }

    public void updateDetails(Charger source) {
        this.name = source.name;
        this.location = source.location;
        this.connectorType = source.connectorType;
        this.powerKw = source.powerKw;
        this.latitude = source.latitude;
        this.longitude = source.longitude;
    }
}
