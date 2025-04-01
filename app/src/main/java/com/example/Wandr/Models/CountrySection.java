package com.example.Wandr.Models;

import java.util.ArrayList;
import java.util.List;

public class CountrySection {
    private String countryName;
    private List<Destination> destinations;

    public CountrySection(String countryName) {
        this.countryName = countryName;
        this.destinations = new ArrayList<>();
    }

    public String getCountryName() {
        return countryName;
    }

    public void setCountryName(String countryName) {
        this.countryName = countryName;
    }

    public List<Destination> getDestinations() {
        return destinations;
    }

    public void setDestinations(List<Destination> destinations) {
        this.destinations = destinations;
    }

    public void addDestination(Destination destination) {
        this.destinations.add(destination);
    }
} 