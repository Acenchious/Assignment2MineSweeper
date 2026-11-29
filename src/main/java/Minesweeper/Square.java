package Minesweeper;                                    // Samma paket som Minesweeper

import javafx.scene.layout.StackPane;                   // Layout som lägger element ovanpå varandra
import javafx.scene.paint.Color;                        // För färgerna
import javafx.scene.shape.Rectangle;                    // Rutans bakgrund
import javafx.scene.text.Font;                          // För att ange textstorlek
import javafx.scene.text.Text;                          // För siffran som visas

public class Square extends StackPane {                 // Square ÄR en Rectangle, med extra egenskaper

    private final int row;
    private final int column;
    private boolean mine = false;
    private boolean revealed = false;
    private boolean flagged = false;
    private int nearbyMines = 0;

    private final Rectangle background;                 // Själva fyrkanten
    private final Text label = new Text();              // Texten som visar antal minor


    public Square(int row, int column, double size) {
        this.row = row;
        this.column = column;

        background = new Rectangle(size, size);
        background.setFill(Color.WHITE);
        label.setFont(Font.font(size / 2));

        getChildren().addAll(background, label);
    }

    public void reset() {                       // Återställer till startläget
        mine = false;
        revealed = false;
        flagged = false;
        nearbyMines = 0;
        background.setFill(Color.WHITE);        // Vit backgrund igen
        label.setText("");
    }

    public int getRow() {                               // Läser rutans rad
        return row;
    }

    public int getColumn() {                            // Läser rutans kolumn
        return column;
    }

    public boolean isMine() {                           // Är rutan en mina?
        return mine;
    }

    public void setMine(boolean mine) {                 // Gör rutan till (eller från) mina
        this.mine = mine;
    }

    public boolean isRevealed() {                       // Är rutan avslöjad?
        return revealed;
    }

    public boolean isFlagged() {                        // Är rutan flaggad?
        return flagged;
    }

    public void setFlagged(boolean flagged) {           // Sätter eller tar bort flagga
        this.flagged = flagged;                         // Sparar värdet
        background.setFill(flagged ? Color.ORANGE : Color.WHITE);  // Orange om flaggad, annars vit
    }

    public int getNearbyMines() {                       // Antal minor runt rutan
        return nearbyMines;
    }

    public void setNearbyMines(int nearbyMines) {       // Sparar antal minor runt rutan
        this.nearbyMines = nearbyMines;
    }

    public void setRevealed(boolean revealed) {         // Avslöjar rutan och ändrar utseendet
        this.revealed = revealed;                       // Sparar värdet
        if (revealed) {                                 // Om rutan avslöjas
            background.setFill(mine ? Color.RED : Color.LIGHTGRAY);    // Röd för mina, annars ljusgrå

            if (!mine) {
                if (nearbyMines > 0) {
                    label.setText(String.valueOf(nearbyMines));
                }
            }
        }
    }
}