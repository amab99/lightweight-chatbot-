package com.dt176g.project.views;

import javax.swing.JFrame;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingConstants;
import javax.swing.JScrollPane;
import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;


import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Public class that extends JFrame. This class represents the chatbots graphical user interface
 * including instructions for the bot and a menu bar. This view displays a user input field,
 * chatbot-typing indicator label, button to send the input message, and a chat area where
 * the users chat with the bot is displayed.
 * @author Amal Abueshareik
 */
public class ChatBotView extends JFrame {

    private final JTextArea chatArea; // Text area for the chat
    private final JTextField inputField; // Text field for the user input
    private final JButton sendButton; // Button for the send message
    private final JLabel typingLabel; // Label for the typing indicator

    /**
     * Class constructor, this constructor initializes and created the chatbots graphical user interface
     * and setting up the required UI components and properties.
     */
    public ChatBotView() {
        setTitle("Travel Destinations Chat-bot");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Main panel with BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(mainPanel);

        JLabel titleLabel = new JLabel("Travel Destinations Chat-bot", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Chat area inside a scroll pane
        chatArea = new JTextArea();
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setEditable(false);
        chatArea.setFont(new Font("SansSerif", Font.PLAIN, 16));
        JScrollPane scrollPane = new JScrollPane(chatArea);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Input field, send button, and typing indicator
        JPanel southPanel = new JPanel(new BorderLayout());
        typingLabel = new JLabel("Bot is typing...");
        typingLabel.setFont(new Font("SansSerif", Font.ITALIC, 14));
        typingLabel.setVisible(false);
        southPanel.add(typingLabel, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new BorderLayout(8, 8));
        inputPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        inputField = new JTextField();
        inputField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        sendButton = new JButton("Send");
        sendButton.setFont(new Font("SansSerif", Font.PLAIN, 16));
        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        southPanel.add(inputPanel, BorderLayout.SOUTH);
        mainPanel.add(southPanel, BorderLayout.SOUTH);

        // Menu bar
        JMenuBar menuBar = new JMenuBar();
        JMenu helpMenu = new JMenu("Help");
        helpMenu.setFont(new Font("SansSerif", Font.PLAIN, 16));
        JMenuItem instructionsItem = new JMenuItem("Instructions");
        instructionsItem.setFont(new Font("SansSerif", Font.PLAIN, 16));
        instructionsItem.addActionListener(this::displayInstructions);
        helpMenu.add(instructionsItem);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);

        // Show instructions on startup
        SwingUtilities.invokeLater(this::getInstructions);
    }

    /**
     * Public method to add action listener to the send button.
     * @param listener the action listener added
     */
    public void addSendButtonListener(ActionListener listener){
        sendButton.addActionListener(listener);
    }

    /**
     * Public method to add action listener to the input field.
     * @param listener the action listener added
     */
    public void addInputFieldListener(ActionListener listener){
        inputField.addActionListener(listener);
    }

    /**
     * Public method to set the typing label visible
     */
    public void showTypingIndicator() {
        typingLabel.setVisible(true);
    }

    /**
     * Public method to set the typing label not-visible
     */
    public void hideTypingIndicator() {
        typingLabel.setVisible(false);
    }

    /**
     * Public method retrieve the user input text
     * @return The user input text
     */
    public String getInputText() {
        return inputField.getText();
    }

    /**
     * Public method to clear the input field
     */
    public void clearInputField(){
        inputField.setText("");
    }

    /**
     * Public method to append the users message
     * @param message The users message
     */
    public void appendUserMessage(String message){
        chatArea.append("You: " + message + "\n");
    }

    /**
     * Public method to append the bots message
     * @param message The bots message
     */
    public void appendBotMessage(String message){
        chatArea.append("Bot: " + message + "\n");
    }

    /**
     * Private method to show the chatbots instructions.
     * @param e The action event added
     */
    private void displayInstructions(ActionEvent e) {
        getInstructions();
    }

    /**
     * Private method to retrieve the chatbots instructions.
     */
    private void getInstructions() {
        JOptionPane.showMessageDialog(
                this,
                """
                Welcome to Travel Destinations Chat-bot!
                
                Usage:
                1. Type your question in the input field.
                2. Press "Send" or hit "Enter".
                3. View the bot's response in the chat area.
                
                You can request an overview of the available destinations, details about a specific destination,
                display available activities in a specific destination, find similar destinations,
                ask about the national dish, or about the best time to visit the destination.
                
                If you ask about details about a specific destination, then you will get follow-up
                questions by the bot to continue as a conversational flow.
                
                Among the commits you can use:
                  - 'overview': Show all available destinations.
                  - 'details about 'x'': Get details about the destination.
                  - 'activities in 'x'': List activities available in the destination.
                  - 'similar to 'x'': Find similar destinations to the given destination.
                  - 'national dish 'x'': Get  the national dish of the destination.
                  - 'best time to visit 'x'': Know the best time to travel to the destination.

                Enjoy exploring travel destinations!
                """,
                "Welcome and Instructions",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
