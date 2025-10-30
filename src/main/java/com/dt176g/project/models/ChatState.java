package com.dt176g.project.models;

import com.dt176g.project.utils.ConversationPhase;

/**
 * Public record that represents the user's conversation state with the chatbot.
 * This record also represents creating new chat states with updated state title, destination, phase,
 * and the boolean yes/no question.
 *
 * @param lastStateTitle  The last recognized state title
 * @param lastDestination The last destination the user asked about
 * @param expectingYesNo  Boolean if the chatbot is waiting for a yes or no response.
 * @param phase           The conversation phase
 *
 * @author Amal Abueshareik
 */
public record ChatState(String lastStateTitle, String lastDestination, boolean expectingYesNo,
                        ConversationPhase phase) {

    /**
     * {@inheritDoc}
     * Public method to retrieve the last recognized state.
     * @return The last recognized state
     */
    @Override
    public String lastStateTitle() {
        return lastStateTitle;
    }

    /**
     * {@inheritDoc}
     * Public method to retrieve the last destination the user asked about.
     * @return The last referenced destination
     */
    @Override
    public String lastDestination() {
        return lastDestination;
    }

    /**
     * {@inheritDoc}
     * Public boolean method to check if the chatbot is expecting yes/no answer from the user.
     * @return true if expecting yes/no answer
     */
    @Override
    public boolean expectingYesNo() {
        return expectingYesNo;
    }

    /**
     * {@inheritDoc}
     * Public method retrieve the current conversation phase
     * @return The current conversation phase
     */
    @Override
    public ConversationPhase phase() {
        return phase;
    }

    /**
     * Public method used to return an initial chat state with the default values.
     * @return The initial state of the conversation
     */
    public static ChatState initialState() {
        return new ChatState(null, null, false, ConversationPhase.IDLE);
    }

    /**
     * Public method that creates new Chat state with updated last state title value.
     * @param newStateTitle new state title
     * @return new ChatState with new state title
     */
    public ChatState withStateTitle(String newStateTitle) {
        return new ChatState(newStateTitle, this.lastDestination, this.expectingYesNo, this.phase);
    }

    /**
     * Public method that creates new Chat state with updated last destination value.
     * @param newDestination The new destination name
     * @return new ChatState with new destination
     */
    public ChatState withDestination(String newDestination) {
        return new ChatState(this.lastStateTitle, newDestination, this.expectingYesNo, this.phase);
    }

    /**
     * Public method that creates new Chat state with updated expectingYesNo value.
     * @param expecting Expecting yes/no answer from the user.
     * @return new ChatState with expectingYesNo replaced
     */
    public ChatState withExpectingYesNo(boolean expecting) {
        return new ChatState(this.lastStateTitle, this.lastDestination, expecting, this.phase);
    }

    /**
     * Public method that creates new Chat state with updated conversation phase.
     * @param newPhase The new conversation phase
     * @return new ChatState with new conversation phase
     */
    public ChatState withPhase(ConversationPhase newPhase) {
        return new ChatState(this.lastStateTitle, this.lastDestination, this.expectingYesNo, newPhase);
    }
}
