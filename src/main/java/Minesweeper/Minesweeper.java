package Minesweeper;

import java.util.ArrayList;                             // Lista som kan växa
import java.util.Collections;                           // För shuffle()
import java.util.List;                                  // Gränssnittet för listor

import javafx.application.Application;                  // Basklassen för JavaFX-program
import javafx.geometry.Insets;                          // För padding
import javafx.scene.Scene;                              // Innehållet i fönstret
import javafx.scene.input.MouseButton;                  // För att skilja på vänster- och högerklick
import javafx.scene.layout.GridPane;                    // Rutnätslayout
import javafx.stage.Stage;                              // Själva fönstret
import javafx.scene.control.Alert;
import javafx.scene.control.Label;                      // Text som visas i fönstret
import javafx.scene.layout.VBox;                        // Lägger element under varandra
import java.util.Optional;
import javafx.application.Platform;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

public class Minesweeper extends Application {          // Gör klassen till ett JavaFX-program

    private static final int ROWS = 10;                  // Antal rader
    private static final int COLS = ROWS;               // Antal kolumner
    private static final int CELL_SIZE = 70;            // Rutornas storlek i pixlar
    private static final int MINES = ROWS*ROWS/6;                 // Antal minor
    private boolean gameOver = false;                   // Sätts till tru om man klickar på en mina
    private boolean winner = false;
    private int counter = MINES;
    private boolean firstClick = true;                  // True tills efter första klicket
    private final Label counterLabel = new Label();


    private final Square[][] squares = new Square[ROWS][COLS];  // Alla rutor, nåbara via [rad][kolumn]

    @Override                                           // Ersätter start() från Application
    public void start(Stage stage) {                    // Körs när programmet startar
        GridPane grid = new GridPane();                 // Skapar rutnätet
        grid.setHgap(2);                                // Mellanrum mellan kolumner
        grid.setVgap(2);                                // Mellanrum mellan rader
        grid.setPadding(new Insets(2));                 // Kant runt rutnätet
        grid.setStyle("-fx-background-color: gray;");   // Grå bakgrund

        for (int row = 0; row < ROWS; row++) {          // Går igenom raderna
            for (int col = 0; col < COLS; col++) {      // Går igenom kolumnerna
                Square square = new Square(row, col, CELL_SIZE);    // Skapar en ruta med position
                square.setOnMouseClicked(event -> {     // Vad som händer vid klick
                    if (gameOver) {
                        return;
                    }
                    if (event.getButton() == MouseButton.PRIMARY) {         // Vänsterklick
                        if (square.isRevealed()) {
                            numberReveal(square);
                            return;
                        }
                        if (firstClick && !square.isFlagged()) {
                            placeMines(square); // Minor placeras, men inte på den klickade rutan
                            firstClick = false;
                        }
                        reveal(square);                 // Avslöja rutan
                    } else if (event.getButton() == MouseButton.SECONDARY) { // Högerklick
                        if (!firstClick && !square.isRevealed()) {
                            boolean nowFlagged = !square.isFlagged();
                            square.setFlagged(nowFlagged);
                            if (nowFlagged) {
                                counter--;
                            } else {
                                counter++;
                            }
                            updateCounterLabel();
                            if (counter == 0) {
                                checkWin();
                            }
                        }
                    }
                });
                squares[row][col] = square;             // Sparar i 2D-arrayen
                grid.add(square, col, row);             // Lägger i rutnätet (kolumn först)
            }
        }
        counterLabel.setStyle("-fx-font-size: 20px;");
        counterLabel.setPadding(new Insets(5));
        updateCounterLabel();

        VBox root = new VBox(counterLabel, grid);

        Scene scene = new Scene(root);
        stage.setTitle("Minesweeper");
        stage.setScene(scene);
        stage.show();
    }


    private List<Square> getAdjacentSquares(int row, int col) {     // Hämtar alla grannar till en ruta
        List<Square> result = new ArrayList<>();        // Resultatlista
        for (int dr = -1; dr <= 1; dr++) {              // Raden över, samma, under
            for (int dc = -1; dc <= 1; dc++) {          // Kolumn vänster, samma, höger
                if (dr == 0 && dc == 0) {               // Hoppa över rutan själv
                    continue;
                }
                int r = row + dr;                       // Grannens rad
                int c = col + dc;                       // Grannens kolumn
                if (r >= 0 && r < ROWS && c >= 0 && c < COLS) {     // Finns grannen i rutnätet?
                    result.add(squares[r][c]);          // Lägg till
                }
            }
        }
        return result;                                  // Returnerar grannarna
    }

    private void placeMines(Square safeSquare) {
        List<Square> candidates = new ArrayList<>();

        for  (int row = 0; row < ROWS; row++) {
            for  (int col = 0; col < COLS; col++) {
                if (squares[row][col] != safeSquare) {  // Hoppar över klickade rutan
                    candidates.add(squares[row][col]);
                }
            }
        }
        Collections.shuffle(candidates);
        for (int i = 0; i < MINES; i++) {
            candidates.get(i).setMine(true);
        }

        for (int row = 0; row < ROWS; row++ ) {
            for (int col = 0; col < COLS; col++) {
                int count = 0;
                for (Square adjacent : getAdjacentSquares(row, col)) {
                    if (adjacent.isMine()) {
                        count++;
                    }
                }
                squares[row][col].setNearbyMines(count);
            }
        }
    }

    public void reveal(Square square) {                     // Avslöjar en ruta (och grannar om det inte finns minor runt)
        if (square.isRevealed() || square.isFlagged()) {    // Redan avslöjad eller flaggad?
            return;
        }
        square.setRevealed(true);                       // Avslöja rutan

        if (square.isMine()) {                          // Klickade man på en mina?
            endGame("Du klickade på en mina!");         // LITEN SAK 1: meddelandet skickas med
            return;                                     // Avbryt, inget mer ska öppnas
        }

        if (!square.isMine() && square.getNearbyMines() == 0) {     // Ingen mina runt rutan
            for (Square adjacent : getAdjacentSquares(square.getRow(), square.getColumn())) {
                reveal(adjacent);                       // Avslöja grannarna (rekursivt)
            }
        }
    }

    private void checkWin() {
        boolean mineFound = false;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Square s = squares[row][col];
                if (!s.isRevealed() && !s.isFlagged()) {
                    s.setRevealed(true);
                    if (s.isMine()) {
                        mineFound = true;
                    }
                }
            }
        }
        if (mineFound) {
            endGame("Du hade flaggat fel ruta!");
        } else {
            winner = true;
            gameOver = true;

            askPlayAgain("Vinst!", "Du vann! Alla minor hittades.");
        }
    }


    private void endGame(String message) {
        gameOver = true;                                // Markerar att spelet är slut

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Square s = squares[row][col];
                if (s.isMine()) {
                    s.setFlagged(false);
                    s.setRevealed(true);
                }
            }
        }

        askPlayAgain("Game over!", message);
    }

    private void updateCounterLabel() {
        counterLabel.setText("Minor kvar: " + counter);
    }

    private void resetGame() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                squares[row][col].reset();
            }
        }
        gameOver = false;
        winner = false;
        firstClick = true;
        counter = MINES;
        updateCounterLabel();
    }

    private void askPlayAgain(String title, String header) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText("Vill du spela igen?");

        ButtonType yes = new ButtonType("Spela igen", ButtonBar.ButtonData.OK_DONE);
        ButtonType no = new ButtonType("Avsluta", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(yes, no);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == yes) {
            resetGame();
        } else {
            Platform.exit();
        }
    }

    private void numberReveal(Square square) {
        if (!square.isRevealed() || square.getNearbyMines() == 0) {
            return;
        }

        List<Square> adjacent = getAdjacentSquares(square.getRow(), square.getColumn());

        int flags = 0;
        for (Square a : adjacent) {
            if (a.isFlagged()) {
                flags++;
            }
        }

        if (flags != square.getNearbyMines()) {
            return;
        }

        for (Square a : adjacent) {
            if (!a.isFlagged() && !a.isRevealed()) {
                if (a.isMine()) {
                    reveal(a);
                    return;
                }
            }
        }
        for (Square a : adjacent) {
            reveal(a);
        }
    }

    public static void main(String[] args) {            // Startpunkt
        launch(args);                                   // Startar JavaFX
    }
}