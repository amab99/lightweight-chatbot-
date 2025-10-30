package com.dt176g.project.controllers;

import com.dt176g.project.views.ChatBotView;
import io.reactivex.rxjava3.subjects.Subject;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Public class implements Action listener for sending message to the chatbot.
 * This listener is triggered when the user click the send button.
 * @author Amal Abueshareik
 */
public class SendMessageListener implements ActionListener {

    // Shared members for easy access
    private final ChatBotView chatBotView;
    private final Subject<String> inputSubject;

    /**
     * Class constructor that initialize the ChatBotView and inputProcessor.
     * @param chatBotView The chat-bot view
     * @param inputSubject The user input processor
     * */
    public SendMessageListener(ChatBotView chatBotView, Subject<String> inputSubject){
        this.chatBotView = chatBotView;
        this.inputSubject = inputSubject;
    }

    /**
     * {@inheritDoc}
     * Method to get the user input and append it on the view, then clear the input field.
     * @param e The event to be processed
     */
    @Override
    public void actionPerformed(ActionEvent e){
        String userInput = chatBotView.getInputText().trim();
        if (!userInput.isEmpty()){
            chatBotView.appendUserMessage(userInput);
            chatBotView.clearInputField();
            inputSubject.onNext(userInput);
        }
    }
}


