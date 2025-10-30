package com.dt176g.project.controllers;

import com.dt176g.project.models.Destination;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;

/**
 * Public class that handles loading the Json data.
 * @author Amal Abueshareik
 */
public class DestinationsLoader {

    private final List<Destination> destinationsList; // List of the available destinations

    /**
     * Class constructor initialize loading the destination list from the path
     */
    public DestinationsLoader() {
        this.destinationsList = loadDestinations("/destinations.json");
    }

    /**
     * Public method to get the destinations list.
     * @return The destinations list
     */
    public List<Destination> getDestinationsList() {
        return destinationsList;
    }

    /**
     * Public method to load a list of destinations from the given path.
     * @param path The json-file path
     * @return A list of destinations parsed from the json file, and returns an empty list if error accords.
     */
    public List<Destination> loadDestinations(String path){
        try(InputStream inputStream = getClass().getResourceAsStream(path)){
            assert inputStream != null;
            String json = new String(inputStream.readAllBytes());
            return new Gson().fromJson(json, new TypeToken<List<Destination>>(){}.getType());
        } catch (IOException | AssertionError e){
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}
