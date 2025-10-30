package com.dt176g.project.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Public class that contains all the needed regex's patterns for the chatbot.
 * This class includes also method to match each user input into the predefined user intents.
 * @author Amal Abueshareik
 */
public class ChatRegexUtils {

    // Regular expressions
    private static final String GREETINGS_PATTERN = "(?i)(hello|hi|hey|good (morning|afternoon|evening))";
    private static final String GOODBYE_PATTERN = "(?i)(bye|goodbye|see you|later|no)";
    private static final String THANK_PATTERN = "(?i)(thank you|thanks|appreciate it)";
    private static final String OVERVIEW_PATTERN = "(?i)(list destinations|show places|what destinations" +
            "|overview|where can I go)";
    private static final String HELP_PATTERN = "(?i)(can you help me|i need help|what can you do)";
    private static final String DETAILS_PATTERN = "(?i)(details about|tell me about|info on)\\s+(.+)";
    private static final String ACTIVITIES_PATTERN = "(?i).*(activities in|what to do in|things to do in)\\s+(.+)";
    private static final String SIMILAR_PATTERN = "(?i)(places like|similar to|alternatives to)\\s+(.+)";
    private static final String NATIONAL_DISH = "(?i)(national dish in|local food in|what to eat in" +
            "|cuisine of)\\s+(.+)";
    private static final String BEST_TIME_PATTERN = "(?i)(best time|best time to visit|ideal time for|" +
            "when(?: is)?(?: the)? best time to visit|when to go to)\\s*(?:to visit\\s+)?(.*)";

    /**
     * Method to match the user input to several regex patterns to detect the user intent.
     * @param input The user input
     * @return A hashmap where each key are user input intent names and values are matchers for the matching patterns.
     */
    public static Map<String, Matcher> matchPatterns(String input){
        HashMap<String, Matcher> matchers = new HashMap<>();
        matchers.put("greetings", Pattern.compile(GREETINGS_PATTERN).matcher(input));
        matchers.put("goodbye", Pattern.compile(GOODBYE_PATTERN).matcher(input));
        matchers.put("thanks", Pattern.compile(THANK_PATTERN).matcher(input));
        matchers.put("overview", Pattern.compile(OVERVIEW_PATTERN).matcher(input));
        matchers.put("help", Pattern.compile(HELP_PATTERN).matcher(input));
        matchers.put("details", Pattern.compile(DETAILS_PATTERN).matcher(input));
        matchers.put("activities", Pattern.compile(ACTIVITIES_PATTERN).matcher(input));
        matchers.put("similar", Pattern.compile(SIMILAR_PATTERN).matcher(input));
        matchers.put("nationalDish", Pattern.compile(NATIONAL_DISH).matcher(input));
        matchers.put("bestTime", Pattern.compile(BEST_TIME_PATTERN).matcher(input));
        return matchers;
    }
}
