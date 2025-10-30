package com.dt176g.project;

import com.dt176g.project.controllers.ChatBotController;
import javax.swing.SwingUtilities;

/**
 * The main starting point for the chatbot Project Assignment. This class initializes the Controller class.
 * @author Amal Abueshareik
 */
public final class Project {
    /**
     * Private Constructor to prevent instantiation of the utility class
     */
    private Project() { // Utility classes should not have a public or default constructor
        throw new IllegalStateException("Utility class");
    }

    /**
     * Main method that initialized the ChatBotController class and start the chatbot.
     * @param args command arguments.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ChatBotController().startBot();
        });
    }
}
