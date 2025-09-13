import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.scene.text.Text;
import javafx.scene.paint.Color;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.application.Platform;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MemoryGameVisual extends Application {

    private final List<Card> cards = new ArrayList<>();
    private Card firstCard = null;
    private Card secondCard = null;
    private int score = 0;
    private Text scoreText;
    private boolean isChecking = false; // Flag to prevent multiple clicks
    private final List<Button> allButtons = new ArrayList<>();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Memory Card Game");

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);

        initializeCards();
        createCardButtons(grid);

        scoreText = new Text("Score: " + score);
        VBox vbox = new VBox(20, scoreText, grid);
        vbox.setAlignment(Pos.CENTER);

        Scene scene = new Scene(vbox, 400, 400);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void initializeCards() {
        for (int i = 1; i <= 8; i++) {
            cards.add(new Card(i));
            cards.add(new Card(i));
        }
        Collections.shuffle(cards);
    }

    private void createCardButtons(GridPane grid) {
        for (int i = 0; i < cards.size(); i++) {
            Card card = cards.get(i);
            Button button = new Button("?");
            button.setPrefSize(50, 50);
            card.setButton(button); // Link the Card to its Button
            allButtons.add(button); // Store all buttons
            grid.add(button, i % 4, i / 4);
            handleCardClick(card, button);
        }
    }

    private void handleCardClick(Card card, Button button) {
        button.setOnAction(event -> {
            // Do nothing if we're already checking a match or the card is already flipped
            if (isChecking || button.getText().equals("?")) {
                if (firstCard == null) {
                    firstCard = card;
                    button.setText(String.valueOf(card.getValue()));
                } else if (firstCard != card) { // Prevent clicking the same card twice
                    secondCard = card;
                    button.setText(String.valueOf(card.getValue()));
                    isChecking = true; // Set flag
                    checkMatch();
                }
            }
        });
    }

    private void checkMatch() {
        if (firstCard.getValue() == secondCard.getValue()) {
            score += 10;
            updateScore();
            firstCard.getButton().setDisable(true);
            secondCard.getButton().setDisable(true);
            firstCard = null;
            secondCard = null;
            isChecking = false; // Reset flag
        } else {
            pauseAndReset();
        }
    }

    private void pauseAndReset() {
        new Thread(() -> {
            try {
                Thread.sleep(1000);
                Platform.runLater(() -> {
                    firstCard.getButton().setText("?");
                    secondCard.getButton().setText("?");
                    firstCard = null;
                    secondCard = null;
                    isChecking = false; // Reset flag
                });
            } catch (InterruptedException ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    private void updateScore() {
        scoreText.setText("Score: " + score);
        scoreText.setFill(Color.GREEN);
    }

    static class Card {
        private final int value;
        private Button button;

        public Card(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }

        public Button getButton() {
            return button;
        }

        public void setButton(Button button) {
            this.button = button;
        }
    }
}