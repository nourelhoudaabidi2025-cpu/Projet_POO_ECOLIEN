package ecoliens.ui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;

/** Petits utilitaires de style partagés par tous les écrans. */
final class Styles {

    static final String FOND = "-fx-background-color: #f9f5f0;";
    static final String VERT = "#1f5c3a";

    private Styles() { }

    static void titre(Label l) {
        l.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + VERT + ";");
    }

    static void sousTitre(Label l) {
        l.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + VERT + ";");
    }

    static void primaire(Button b) {
        b.setStyle("-fx-background-color: " + VERT + "; -fx-text-fill: white; -fx-font-weight: bold;");
    }

    static void secondaire(Button b) {
        b.setStyle("-fx-background-color: #e0d9cf; -fx-text-fill: #333333;");
    }

    static void message(Label l, boolean erreur) {
        l.setStyle("-fx-text-fill: " + (erreur ? "#b3261e" : VERT) + "; -fx-font-weight: bold;");
    }
}
