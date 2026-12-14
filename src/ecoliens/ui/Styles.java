package ecoliens.ui;

import ecoliens.model.CategorieLot;
import ecoliens.model.StatutLot;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.function.Function;

/** Utilitaires de style partagés par tous les écrans : la mise en forme est dans ecolien.css. */
final class Styles {

    static final String CSS = "ecolien.css";

    private Styles() { }

    /** Charge la feuille de style commune sur la scène. */
    static void appliquer(Scene scene) {
        URL url = Styles.class.getResource(CSS);
        if (url != null) {
            scene.getStylesheets().add(url.toExternalForm());
        }
    }

    static void titre(Label l) {
        l.getStyleClass().add("titre");
    }

    static void sousTitre(Label l) {
        l.getStyleClass().add("sous-titre");
    }

    static void primaire(Button b) {
        b.getStyleClass().add("bouton-primaire");
    }

    static void secondaire(Button b) {
        b.getStyleClass().add("bouton-secondaire");
    }

    static void message(Label l, boolean erreur) {
        l.getStyleClass().removeAll("message-ok", "message-erreur");
        l.getStyleClass().add(erreur ? "message-erreur" : "message-ok");
    }

    /** Bandeau vert en haut de page : titre, sous-titre et boutons d'action à droite. */
    static HBox entete(String titre, String sousTexte, Node... actions) {
        Label lblTitre = new Label(titre);
        lblTitre.getStyleClass().add("entete-titre");
        Label lblSous = new Label(sousTexte);
        lblSous.getStyleClass().add("entete-sous");
        VBox textes = new VBox(2, lblTitre, lblSous);

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        HBox barre = new HBox(10);
        barre.getChildren().add(textes);
        barre.getChildren().add(espace);
        barre.getChildren().addAll(actions);
        barre.setAlignment(Pos.CENTER_LEFT);
        barre.getStyleClass().add("entete");
        return barre;
    }

    /** Carte blanche avec un titre de section et son contenu. */
    static VBox carte(String titreCarte, Node... contenu) {
        Label lbl = new Label(titreCarte);
        sousTitre(lbl);
        VBox carte = new VBox(10);
        carte.getChildren().add(lbl);
        carte.getChildren().addAll(contenu);
        carte.getStyleClass().add("carte");
        return carte;
    }

    /** Tuile de chiffre clé. La valeur est le premier enfant (Label) pour pouvoir la mettre à jour. */
    static VBox statistique(String valeur, String libelle, String variante) {
        Label lblValeur = new Label(valeur);
        lblValeur.getStyleClass().add("stat-valeur");
        Label lblLibelle = new Label(libelle);
        lblLibelle.getStyleClass().add("stat-libelle");
        VBox tuile = new VBox(2, lblValeur, lblLibelle);
        tuile.getStyleClass().addAll("stat", variante);
        tuile.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(tuile, Priority.ALWAYS);
        return tuile;
    }

    /** Met à jour la valeur d'une tuile créée par {@link #statistique}. */
    static void majStatistique(VBox tuile, String valeur) {
        ((Label) tuile.getChildren().get(0)).setText(valeur);
    }

    /** Affiche les éléments d'une liste sous forme de cartes : titre en gras et détail en dessous. */
    static <T> void listeFormatee(ListView<T> liste, Function<T, String> titre, Function<T, String> detail) {
        liste.setCellFactory(lv -> new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean vide) {
                super.updateItem(item, vide);
                if (vide || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label lblTitre = new Label(titre.apply(item));
                lblTitre.getStyleClass().add("lot-titre");
                Label lblDetail = new Label(detail.apply(item));
                lblDetail.getStyleClass().add("lot-detail");
                setText(null);
                setGraphic(new VBox(2, lblTitre, lblDetail));
            }
        });
    }

    static String libelleCategorie(CategorieLot c) {
        return c == CategorieLot.INVENDU_ALIMENTAIRE ? "Invendu alimentaire" : "Biodéchet compost";
    }

    static String libelleStatut(StatutLot s) {
        switch (s) {
            case DISPONIBLE: return "Disponible";
            case RESERVE:    return "Réservé";
            default:         return "Collecté";
        }
    }
}
