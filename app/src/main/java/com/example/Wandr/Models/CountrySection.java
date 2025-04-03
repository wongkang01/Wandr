package com.example.Wandr.Models;

import java.util.List;

public class CountrySection {
    private String countryName;
    private String description;
    private List<Destination> destinations;

    public CountrySection(String countryName, String description, List<Destination> destinations) {
        this.countryName = countryName;
        this.description = description;
        this.destinations = destinations;
    }

    public String getCountryName() {
        return countryName;
    }

    public void setCountryName(String countryName) {
        this.countryName = countryName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Destination> getDestinations() {
        return destinations;
    }

    public void setDestinations(List<Destination> destinations) {
        this.destinations = destinations;
    }
} 