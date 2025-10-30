package com.dt176g.project.models;

/**
 * Public record that summarize the chatbots response message and its new state after processing the user query.
 *
 * @param message  The bot's response message
 * @param newState The chats new state
 *
 * @author Amal Abueshareik
 */
public record BotResponse(String message, ChatState newState) {

    /**
     * {@inheritDoc}
     * Public method to retrieve the bot's response.
     * @return The bot's response message
     */
    @Override
    public String message() {
        return message;
    }

    /**
     * {@inheritDoc}
     * Public method to retrieve the chats new state
     * @return The chats new state
     */
    @Override
    public ChatState newState() {
        return newState;
    }
}
