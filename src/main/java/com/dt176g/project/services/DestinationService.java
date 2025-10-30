package com.dt176g.project.services;

import com.dt176g.project.models.Destination;
import com.dt176g.project.utils.ChatRegexUtils;
import io.reactivex.rxjava3.core.Observable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;

/**
 * Public class that is responsible for handling the business logic of retrieving various information
 * about the destinations. This class implements methods to retrieve all available destinations
 * from the list, to find similar destinations for a specific destination,
 * to retrieve a specific destination's details, to retrieve the national dish for a destination,
 * and to retrieve all available activities in a specific destination.
 * @author Amal Abueshareik
 */
public class DestinationService {

    private final List<Destination> destinationsList; // List of all the destinations

    /**
     * Class constructor that initialize the list of all available destinations.
     * @param destinationsList The destinations list
     */
    public DestinationService(List<Destination> destinationsList){
        this.destinationsList = destinationsList;
    }

    /**
     * Public method used to get an overview of all available travel destinations to explore using an observable.
     * @return An observable string that emits the destinations as multiple rows
     */
    public Observable<String> getDestinationsOverview(){
        return Observable.create(emitter -> {
            StringBuilder overview = new StringBuilder("Here are an overview of destinations to explore: \n");
            // Append each destination
            for (Destination destination : destinationsList){
                overview.append("- ")
                        .append(destination.getName())
                        .append("\n");
            }
            // Emmit into one message
            emitter.onNext(overview.toString());
            emitter.onComplete();
        });
    }

    /**
     * Private method that uses Jaccard similarity to calculate the similarity between two
     * travel destinations based on the tags they have.
     * @param firstDestination The first destination
     * @param secondDestination The second destination
     * @return The similarity in the range [0,1].
     */
    private double calculateSimilarity(Destination firstDestination, Destination secondDestination){
        Set<String> tag1 = new HashSet<>(firstDestination.getTags());
        Set<String> tag2 = new HashSet<>(secondDestination.getTags());
        Set<String> intersection = new HashSet<>(tag1);
        Set<String> union = new HashSet<>(tag1);

        intersection.retainAll(tag2);
        union.addAll(tag2);
        return union.isEmpty() ? 0 : (double) intersection.size() / union.size();
    }

    /**
     * Public method used to find similar destinations to the given destination based on the tags'
     * similarity of the destinations.
     * @param destinationName The given travel destination name
     * @return An observable string of similar destinations that is found.
     */
    public Observable<String> findSimilarDestinations(String destinationName){
        // Find the travel destination by its name
        Destination destination = destinationsList.stream()
                .filter(d -> d.getName().equalsIgnoreCase(destinationName))
                .findFirst()
                .orElse(null);

        // If the requested destination does not exist in the list, emit error message
        if (destination == null){
            return Observable.just("Sorry, we have no destination matching \""
                    + destinationName + "\" in our system.");
        }

        // Find 10 similar destination
        List<Destination> similarDest = destinationsList.stream()
                .filter(d -> !d.getName().equalsIgnoreCase(destination.getName()))
                .sorted((d1, d2) -> Double.compare(calculateSimilarity(d2, destination),
                        calculateSimilarity(d1, destination)))
                .limit(10)
                .toList();

        // If no similar destinations found for the given destination
        if (similarDest.isEmpty()){
            return Observable.just("No similar destinations found to " + destinationName);
        }

        // Building a string with the similar destinations as a response
        StringBuilder response = new StringBuilder("\n Travel destinations similar to " +
                destination.getName() + ":\n");
        for (Destination dest : similarDest){
            response.append("- ").append(dest.getName()).append(" (").append(dest.getCountry()).append(")\n");

        }
        return Observable.just(response.toString());
    }

    /**
     * Public method used to retrieve specific destination's details, including a short description
     * and the best time to visit it.
     * @param input The users input
     * @return An observable string of a short description of the destination.
     */
    public Observable<String> getDestinationDetails(String input) {
        // Match the users input against the details pattern
        Matcher detailsMatcher = ChatRegexUtils.matchPatterns(input).get("details");

        // If no match, emmit an error message
        if (!detailsMatcher.find()) {
            return Observable.just("Could not parse the destination name. Please try again.");

        }

        // Find the destination by name
        String destinationName = detailsMatcher.group(2).replaceAll("[^\\p{L}\\p{N}\\s]", "").trim();
        Destination destination = destinationsList.stream()
                .filter(d -> d.getName().equalsIgnoreCase(destinationName))
                .findFirst()
                .orElse(null);

        // If the destination is not found, return error message
        if (destination == null) {
            return Observable.just("No details found for \"" + destinationName + "\".");
        }

        // Return the formatted string with the destination details
        return Observable.just(String.format("%s, %s The best time to visit %s is in %s. Feel free to ask me" +
                        " about its activities or the national dish.",
                        destination.getName(), destination.getDescription(), destination.getName(),
                destination.getBestTimeToVisit())
        );
    }

    /**
     * Public method used to retrieve a specific destination's national dish.
     * @param input The users input
     * @return An observable string of with the destinations national dish info.
     */
    public Observable<String> getNationalDish(String input) {
        // Match the users input against the nationalDish pattern
        Matcher dishMatcher = ChatRegexUtils.matchPatterns(input).get("nationalDish");

        // If no match, emmit an error message
        if (!dishMatcher.find()) {
            return Observable.just("Could not parse the destination name with a national dish");
        }

        // Search for matching destination to the users input
        String destinationName = dishMatcher.group(2).replaceAll("[^\\p{L}\\p{N}\\s]", "").trim();
        Destination destination = destinationsList.stream()
                .filter(d -> d.getName().equalsIgnoreCase(destinationName))
                .findFirst()
                .orElse(null);

        // If the destination is found, return an observable emitting a string with the national dish info name
        if (destination != null){
            return Observable.just(destination.getName() + " is famous for " +
                    destination.getNationalDish() + "!");
        } else {
            return Observable.just("No national dish info found for \"" + destinationName + "\".");
        }
    }

    /**
     * Public method used to retrieve specific destination's available activities.
     * @param destinationName The name of the destination
     * @return An observable string of with the available activities in the destination.
     */
    public Observable<String> getActivities(String destinationName){
        // Find the travel destination by its name
        Destination destination = destinationsList.stream()
                .filter(d -> d.getName().equalsIgnoreCase(destinationName))
                .findFirst()
                .orElse(null);

        // If the requested destination does not exist in the list, emit error message
        if (destination == null) {
            return Observable.just("Sorry, I could not find activities for \"" + destinationName + "\".");
        }

        // If the destination is found, return a string with the available activities,
        // else display an error message
        if (!destination.getActivities().isEmpty()){
            StringBuilder response = new StringBuilder("Activities available in " + destination.getName() + ":\n");
            for (String activity : destination.getActivities()){
                response.append("- ").append(activity).append("\n");
            }
            return Observable.just(response.toString());
        } else {
            return Observable.just("No activities found for " + destination.getName() + ".");
        }

    }

    /**
     * Public method used to retrieve the best time of the year to visit a specific destination.
     * @param input The users input
     * @return An observable string of with the best time to visit the requested destination.
     */
    public Observable<String> getBestTimeToVisit(String input) {

        // Match the users input against the bestTime pattern
        Matcher timeMatcher = ChatRegexUtils.matchPatterns(input).get("bestTime");

        // If no match, emmit an error message
        if (!timeMatcher.find()) {
            return Observable.just("Could not parse the destination name for travel time.");
        }

        // Search for matching destination to the users input
        String destinationName = timeMatcher.group(2).replaceAll("[^\\p{L}\\p{N}\\s]", "").trim();
        Destination destination = destinationsList.stream()
                .filter(d -> d.getName().equalsIgnoreCase(destinationName))
                .findFirst()
                .orElse(null);

        // If the destination is found, return a observable emitting a string with the
        // best time to visit the destination, else display an error message
        if(destination != null){
            return Observable.just("The best time to visit " + destination.getName() + " is " +
                    destination.getBestTimeToVisit() + ".");
        } else {
            return Observable.just("No travel time info found for \"" + destinationName + "\".");
        }
    }
}
