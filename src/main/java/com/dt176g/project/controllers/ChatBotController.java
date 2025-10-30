package com.dt176g.project.controllers;

import com.dt176g.project.models.BotResponse;
import com.dt176g.project.models.ChatState;
import com.dt176g.project.services.DestinationService;
import com.dt176g.project.utils.ChatRegexUtils;
import com.dt176g.project.utils.ConversationPhase;
import com.dt176g.project.views.ChatBotView;
import io.reactivex.rxjava3.core.BackpressureStrategy;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.observables.ConnectableObservable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import io.reactivex.rxjava3.subjects.BehaviorSubject;
import io.reactivex.rxjava3.subjects.PublishSubject;

import javax.swing.*;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;

/**
 * Public class 'ChatBotController' that represents the controller of the chatbot.
 * This class manages the control of the chatbot logic by reactive processing given the user input
 * and generating the bots response by initializing reactive streams. It's also responsible for maintaining
 * the chat state and generating chatbot responses and updating the GUI.
 * @author Amal Abueshareik
 */
public class ChatBotController {

    // Shared members for easy access
    private final DestinationService destinationService;
    private final ChatBotView chatBotView;
    private final PublishSubject<String> inputSubject;
    private final CompositeDisposable disposable;
    private final BehaviorSubject<ChatState> stateSubject;

    /**
     * Class constructor that initializes loading the destinations, sets up the reactive streams and
     * adds action listeners for the button and input field.
     */
    public ChatBotController() {
        DestinationsLoader destinationsLoader = new DestinationsLoader();
        this.chatBotView = new ChatBotView();
        this.destinationService = new DestinationService(destinationsLoader.getDestinationsList());
        this.disposable = new CompositeDisposable();
        this.inputSubject = PublishSubject.create();
        this.stateSubject = BehaviorSubject.createDefault(ChatState.initialState());

        // Setup reactive streams and observers
        this.setupReactiveStreams();

        // Add action listener to the send button and input field.
        this.chatBotView.addSendButtonListener(new SendMessageListener(chatBotView, inputSubject));
        this.chatBotView.addInputFieldListener(new SendMessageListener(chatBotView, inputSubject));
    }

    /**
     * Private method used to handle the chatbot response and display it on the view.
     * @param msg The response message
     */
    private void handleBotResponse(String msg){
        if ("Bot is typing...".equals(msg)) {
            chatBotView.showTypingIndicator();
        } else {
            // Hide the typing indicator after 1 sec and display the bots response message
            Timer timer = new Timer(1000, evt -> {
                chatBotView.hideTypingIndicator();
                chatBotView.appendBotMessage(msg);
            });
            timer.setRepeats(false);
            timer.start();
        }
    }

    /**
     * Private method to set up reactive streams to process the user input logic
     * and the systematic system messages that is merged for a combined data system.
     */
    private void setupReactiveStreams(){

        ConnectableObservable<String> userInputObservable = inputSubject
                // Wait 500ms before user input processing
                .debounce(500, TimeUnit.MILLISECONDS)
                // Process on a background thread
                .observeOn(Schedulers.computation())
                .publish();

        // Buffer inputs and filter out empty buffers
        Observable<List<String>> bufferedInputs = userInputObservable
                .buffer(2000, TimeUnit.MILLISECONDS)
                .filter(batch -> !batch.isEmpty());

        // Observe the buffered input batches
        disposable.add(bufferedInputs
                .subscribe(batch -> System.out.println("[BUFFERED] User typed " + batch.size() +
                                " messages in the last 2s: " + batch), Throwable::printStackTrace
                )
        );

        // Use Flowable for backpressure-sensitive operations
        Flowable<String> userInputFlowable = userInputObservable.toFlowable(BackpressureStrategy.DROP);
        // Set up subscription to process the users inputs and the chatbots' response (Observer for chatbot responses).
        disposable.add(userInputFlowable
                        // switch to process each user input
                        .switchMap(this::processUserInput)
                        // Error handling if error accords when process input
                        .onErrorResumeNext(throwable -> Flowable.just("Oops! Something went wrong." +
                                " Please try again."))
                        .retry(1)
                        // Update the bots response on the view
                        .subscribe(
                                message -> SwingUtilities.invokeLater(() -> handleBotResponse(message)),
                                Throwable::printStackTrace
                        )
        );

        // Merge system messages with the user input stream for combined logging (every 3 sec)
        Flowable<String> systemMsg = Flowable.interval(3000, TimeUnit.MILLISECONDS)
                .map(t -> "System update: All systems operational at " + (t * 30) + " seconds.");

        // Merge user input stream with system message
        Flowable<String> loggingStream = Flowable.merge(userInputFlowable, systemMsg);

        // Observer for logging logic
        disposable.add(loggingStream.subscribe(
                        input -> System.out.println("[LOGGER] Received: " + input),
                        Throwable::printStackTrace
                )
        );

        // Connect to the multicasted user input stream
        userInputObservable.connect();
    }

    /**
     * Private method used to process a user input and generate the chatbots' response.
     * This method also set up the chatbot typing indicator.
     * @param input The user input raw
     * @return Combined typing indicator with the chatbots response based on the users input.
     */
    private Flowable<String> processUserInput(String input){
        Flowable<String> typingIndicator = Flowable.just("Bot is typing...")
                .delay(0, TimeUnit.SECONDS)
                // Process on a background thread
                .subscribeOn(Schedulers.computation());

        return Flowable.concat(typingIndicator, generateResponse(input)
                // Update the chat state
                .map(reply -> {stateSubject.onNext(reply.newState());
                    return reply.message();
                })
        );
    }

    /**
     * Private method used to generate the chatbots response based on the given user input and the current state.
     * @param input The given input
     * @return The chatbots response
     */
    private Flowable<BotResponse> generateResponse(String input) {
        ChatState currentState = stateSubject.getValue();
        // If we are currently expecting a yes/no answer, handle that first
        assert currentState != null;
        if (currentState.expectingYesNo()) {
            return handleYesNoResponse(input, currentState);
        }

        // Parse the user input and then handle the follow-up steps within the same pipeline
        return parseUserInput(input, currentState).flatMap(this::handleFollowUpSteps);
    }

    /**
     * Private method used to handle if follow-up prompts are needed.
     * This method checks if the last state matches details, and if there is a valid destination,
     * then it give a follow-up question if the user want to see some similar destination.
     * @param response The chatbots last response
     * @return The chatbots response with follow-up prompts
     */
    private Flowable<BotResponse> handleFollowUpSteps(BotResponse response){
        if (response.message().startsWith("No details found")) {
            return Flowable.just(response);
        }
        ChatState state = response.newState();
        Flowable<BotResponse> mainFlow = Flowable.just(response);

        if ("details".equalsIgnoreCase(state.lastStateTitle()) && state.lastDestination() != null) {
            BotResponse followUp = new BotResponse(
                    "Would you like to see 10 similar destinations to " + state.lastDestination()
                            + "? (yes/no)",
                    state.withPhase(ConversationPhase.DETAILS_PROMPTING_SIMILAR).withExpectingYesNo(true));
            return Flowable.concat(mainFlow, Flowable.just(followUp));
        }

        return mainFlow;
    }

    /**
     * Private method to create a sequence of the first and second chatbot replies.
     * @param responseMsg The main chatbot response message
     * @param followUpMsg The follow-up question
     * @param nextPhase The coming conversation phase
     * @param currentState The chatbots current conversation state
     * @return Both the main and follow-up responses.
     */
    private Flowable<BotResponse> createFollowUp(String responseMsg, String followUpMsg,
                                                 ConversationPhase nextPhase, ChatState currentState){
        ChatState newState = currentState.withPhase(nextPhase).withExpectingYesNo(true);
        BotResponse firstMsg = new BotResponse(responseMsg, currentState);
        BotResponse secondMsg = new BotResponse(followUpMsg, newState);
        return Flowable.just(firstMsg, secondMsg);
    }

    /**
     * Private method used to handle the users yes/no response. This method executes the next step
     * in the conversation based on the conversation phase.
     * @param input The users yes/no response
     * @param currentState The current chat state
     * @return The chatbots responses
     */
    private Flowable<BotResponse> handleYesNoResponse(String input, ChatState currentState) {

        // If the users response was yes
        if (isYes(input)) {
            return switch (currentState.phase()) {
                case DETAILS_PROMPTING_SIMILAR ->
                        // Give similar destinations to the lastly requested destination
                        destinationService.findSimilarDestinations(currentState.lastDestination())
                                .toFlowable(BackpressureStrategy.BUFFER).flatMap(similarReply -> {
                                    // Then, give a follow-up question about national dish
                                    String followUp = "Would you like to see the national dish for "
                                            + currentState.lastDestination() + "? (yes/no)";
                                    return createFollowUp(similarReply, followUp,
                                            ConversationPhase.SIMILAR_PROMPTING_NATIONAL_DISH, currentState);
                                });
                case SIMILAR_PROMPTING_NATIONAL_DISH ->
                        // Give the national dish of the lastly requested destination
                        destinationService
                                .getNationalDish("National dish in " + currentState.lastDestination())
                                .toFlowable(BackpressureStrategy.BUFFER).flatMap(nationalDishReply -> {
                                    // Then, give a follow-up question about activities
                                    String followUp = "Would you like to see the activities in "
                                            + currentState.lastDestination() + "? (yes/no)";
                                    return createFollowUp(nationalDishReply, followUp,
                                            ConversationPhase.NATIONAL_DISH_PROMPTING_ACTIVITIES, currentState);
                                });
                case NATIONAL_DISH_PROMPTING_ACTIVITIES ->
                        // Give activities for the lastly requested destination and go to the initial state
                        destinationService.getActivities(currentState.lastDestination())
                                .toFlowable(BackpressureStrategy.BUFFER).map(activitiesReply ->
                                        new BotResponse(activitiesReply, ChatState.initialState())
                                );
                default -> Flowable.just(new BotResponse(
                        "Oops, something went wrong!",
                        ChatState.initialState()
                ));
            };

        } else if (isNo(input)) {
            // If the users response was no, go to the initial chat state
            return Flowable.just(new BotResponse(
                    "Okay, let me know if there's anything else I can help with!",
                    ChatState.initialState()
            ));
        } else {
            return Flowable.just(new BotResponse(
                    "I was expecting a 'yes' or 'no'. Please try again.", currentState
            ));
        }
    }

    /**
     * Private method that uses regex matchers to parse the user input,
     * and map it into the fitting action.
     * @param input The users input
     * @param currentState The chatbots conversation current state
     * @return The chatbots response
     */
    private Flowable<BotResponse> parseUserInput(String input, ChatState currentState){
        Map<String, Matcher> matchers = ChatRegexUtils.matchPatterns(input);

        try {
            // Check each intent and map it into the fitting action
            if (matchers.get("greetings").find()){
                return Flowable.just(new BotResponse("Hello! How can i assist you today?",
                        currentState.withStateTitle("greetings").withPhase(ConversationPhase.IDLE)));
            } else if (matchers.get("thanks").find()){
                return Flowable.just(new BotResponse("Glad I could help you! Anything else?",
                        currentState.withStateTitle("thanks").withPhase(ConversationPhase.IDLE)));
            } else if (matchers.get("goodbye").find()) {
                return Flowable.just(new BotResponse("Thank you for contacting me. Goodbye!",
                        ChatState.initialState()));
            } else if (matchers.get("help").find()) {
                return Flowable.just(
                        new BotResponse("Sure! Ask me about details, national dish," +
                                " activities, best time to visit, or similar places.",
                        currentState.withStateTitle("help").withPhase(ConversationPhase.IDLE)));
            } else if (matchers.get("overview").find()) {
                return destinationService.getDestinationsOverview()
                        .toFlowable(BackpressureStrategy.BUFFER).map(line -> new BotResponse(line,
                        currentState.withStateTitle("overview").withPhase(ConversationPhase.IDLE)));
            } else if (matchers.get("details").find()) {
                String dest = matchers.get("details").group(2)
                        .replaceAll("[^\\p{L}\\p{N}\\s]", "").trim();
                Observable<String> detailsFlow = destinationService.getDestinationDetails(input);
                ChatState newState = currentState.withStateTitle("details")
                        .withDestination(dest)
                        .withPhase(ConversationPhase.IDLE);
                return detailsFlow.toFlowable(BackpressureStrategy.BUFFER).map(line -> new BotResponse(line, newState));
            } else if (matchers.get("similar").find()){
                String dest = matchers.get("similar").group(2)
                        .replaceAll("[^\\p{L}\\p{N}\\s]", "").trim();
                Observable<String> similarFlow = destinationService.findSimilarDestinations(dest);
                ChatState newState = currentState.withStateTitle("similar")
                        .withDestination(dest)
                        .withPhase(ConversationPhase.IDLE);
                return similarFlow.toFlowable(BackpressureStrategy.BUFFER).map(line -> new BotResponse(line, newState));
            } else if (matchers.get("bestTime").find()) {
                Observable<String> timeFlow = destinationService.getBestTimeToVisit(input);
                ChatState newState = currentState.withStateTitle("bestTime")
                        .withPhase(ConversationPhase.IDLE);
                return timeFlow.toFlowable(BackpressureStrategy.BUFFER).map(line -> new BotResponse(line, newState));
            }else if (matchers.get("nationalDish").find()) {
                Observable<String> nationalDishFlow = destinationService.getNationalDish(input);
                ChatState newState = currentState.withStateTitle("nationalDish")
                        .withPhase(ConversationPhase.IDLE);
                return nationalDishFlow.toFlowable(BackpressureStrategy.BUFFER).map(line -> new BotResponse(line, newState));
            }  else if (matchers.get("activities").find()){
                String dest = matchers.get("activities").group(2)
                        .replaceAll("[^\\p{L}\\p{N}\\s]", "").trim();
                Observable<String> actFlow = destinationService.getActivities(dest);
                ChatState newState = currentState.withStateTitle("activities")
                        .withPhase(ConversationPhase.IDLE);
                return actFlow.toFlowable(BackpressureStrategy.BUFFER).map(line -> new BotResponse(line, newState));
            } else {
                return Flowable.just(
                        new BotResponse("Sorry, I didn't understand that. Try something else !",
                        currentState.withStateTitle("unknown").withPhase(ConversationPhase.IDLE)));
            }
        } catch (Exception e){
            e.printStackTrace();
            return Flowable.just(new BotResponse("Oops! Something went wrong.", currentState));
        }
    }

    /**
     * Private boolean method used to check if user input is "yes."
     * @param input The user input
     * @return True if the user input is "yes", "y", "yeah" or "sure"
     */
    private boolean isYes(String input) {
        String lower = input.toLowerCase();
        return lower.equals("yes") || lower.equals("y") || lower.equals("yeah") || lower.equals("sure");
    }

    /**
     * Private boolean method used to check if user input is "no"
     * @param input The user input
     * @return True if the user input is "no", "n" or "nope"
     */
    private boolean isNo(String input) {
        String lower = input.toLowerCase();
        return lower.equals("no") || lower.equals("n") || lower.equals("nope");
    }

    /**
     * Public method to set the chatbot view visible when start the application.
     */
    public void startBot() {
        chatBotView.setVisible(true);
        chatBotView.setLocationRelativeTo(null);
    }
}
