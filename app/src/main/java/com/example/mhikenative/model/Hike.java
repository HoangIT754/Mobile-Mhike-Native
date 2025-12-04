package com.example.mhikenative.model;

public class Hike {
    private long id;

    private String name;            // required
    private String location;        // required
    private String date;            // required - format yyyy-MM-dd
    private boolean parking;        // required
    private double lengthKm;        // required
    private String difficulty;      // required
    private String description;     // optional

    // 2 extra fields
    private String weather;         // optional
    private int maxGroupSize;       // extra

    public Hike() {}

    public Hike(long id, String name, String location, String date,
                boolean parking, double lengthKm, String difficulty,
                String description, String weather, int maxGroupSize) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.date = date;
        this.parking = parking;
        this.lengthKm = lengthKm;
        this.difficulty = difficulty;
        this.description = description;
        this.weather = weather;
        this.maxGroupSize = maxGroupSize;
    }

    // getters & setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public boolean isParking() { return parking; }
    public void setParking(boolean parking) { this.parking = parking; }

    public double getLengthKm() { return lengthKm; }
    public void setLengthKm(double lengthKm) { this.lengthKm = lengthKm; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getWeather() { return weather; }
    public void setWeather(String weather) { this.weather = weather; }

    public int getMaxGroupSize() { return maxGroupSize; }
    public void setMaxGroupSize(int maxGroupSize) { this.maxGroupSize = maxGroupSize; }
}
