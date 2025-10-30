package com.dt176g.project.utils;

/**
 * Public class to enum the possible conversation phase.
 * This helps the chatbot with the follow-up question to get a flow conversation.
 * @author Amal Abueshareik
 */
public enum ConversationPhase {
    IDLE, // Not in a multistep flow
    DETAILS_PROMPTING_SIMILAR, // If the user wants similar destinations
    SIMILAR_PROMPTING_NATIONAL_DISH, // If the user wants the national dish of the destination
    NATIONAL_DISH_PROMPTING_ACTIVITIES // If the user wants available activities in the same destination
}