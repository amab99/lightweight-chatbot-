package com.dt176g.project.models;

import java.util.List;

/**
 * Public record that represents a travel destination.
 * This class defines the destinations name, country, list of activities, national dish, best time to visit it,
 * description, and list of destination tags.
 * @author Amal Abueshareik
 */
public class Destination {

    // Shared members for easy access
    private final String name;
    private final String country;
    private final List<String> activities;
    private final String nationalDish;
    private final String bestTimeToVisit;
    private final String description;
    private final List<String> tags;

    /**
     * Class constructor initialize a travel destination with its details.
     * @param name The destinations name
     * @param country The country where the destination is
     * @param activities The activity list that is available
     * @param nationalDish The destinations national dish
     * @param bestTimeToVisit The best time to visit the destination
     * @param description A description of the destination
     * @param tags A list of tags associated to the destination
     */
    public Destination(String name, String country, List<String> activities, String nationalDish,
                       String bestTimeToVisit, String description, List<String> tags) {
        this.name = name;
        this.country = country;
        this.activities = activities;
        this.nationalDish = nationalDish;
        this.bestTimeToVisit = bestTimeToVisit;
        this.description = description;
        this.tags = tags;
    }

    /**
     * Public method to retrieve the destinations name
     * @return The destinations name
     */
    public String getName() {
        return name;
    }

    /**
     * Public method to retrieve the country where the destination is located
     * @return The destinations country
     */
    public String getCountry() {
        return country;
    }

    /**
     * Public method to retrieve list of activities available in the destination.
     * @return List of activities
     */
    public List<String> getActivities() {
        return activities;
    }

    /**
     * Public method to retrieve the national dish of the destination
     * @return The national dish of the destination
     */
    public String getNationalDish() {
        return nationalDish;
    }

    /**
     * Public method to retrieve the best time to visit the destination
     * @return The best time to visit the destination
     */
    public String getBestTimeToVisit() {
        return bestTimeToVisit;
    }

    /**
     * Public method to retrieve a description of the destination
     * @return The destinations description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Public method to retrieve a list of tags associated with the destinations
     * @return A list of tags
     */
    public List<String> getTags() {
        return tags;
    }
}