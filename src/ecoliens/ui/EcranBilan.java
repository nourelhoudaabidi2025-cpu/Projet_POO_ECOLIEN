package ecoliens.ui;

import ecoliens.model.Lot;
import ecoliens.model.StatutLot;
import ecoliens.service.GestionnaireEcoLien;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Écran 4 : bilan d'impact écologique global (BF-06, RG-05), accessible à tous les profils. */
public class EcranBilan {

    private final Stage stage;
    private final GestionnaireEcoLien gestionnaire;
    private final Parent retour;

    public EcranBilan(Stage stage, GestionnaireEcoLien gestionnaire, Parent retour) {
        this.stage = stage;
        this.gestionnaire = gestionnaire;
        this.retour = retour;
    }

    public Parent getView() {
        int disponibles = 0;
        int reserves = 0;
        int collectes = 0;
        for (Lot lot : gestionnaire.getLots()) {
            if (lot.getStatut() == StatutLot.DISPONIBLE) disponibles++;
            else if (lot.getStatut() == StatutLot.RESERVE) reserves++;
            else collectes++;
        }

        // --- Bandeau ---
        Button btnRetour = new Button("Retour");
        Styles.secondaire(btnRetour);
        btnRetour.setOnAction(e -> stage.getScene().setRoot(retour));
        HBox entete = Styles.entete("Bilan d'impact écologique",
                "Valorisation globale de la plateforme ECOLIEN", btnRetour);

        // --- Indicateurs principaux (RG-05) ---
        HBox principaux = new HBox(16,
                Styles.statistique(String.format("%.2f kg", gestionnaire.calculerPoidsTotalValorise()),
                        "Masse totale valorisée", "vert"),
                Styles.statistique(String.format("%.2f kg", gestionnaire.calculerImpactGlobal()),
                        "CO₂ évité (estimation)", "beige"));

        // --- Détail des lots et réservations ---
        HBox detail = new HBox(16,
                Styles.statistique(String.valueOf(disponibles), "Lots disponibles", "clair"),
                Styles.statistique(String.valueOf(reserves), "Lots réservés", "clair"),
                Styles.statistique(String.valueOf(collectes), "Lots collectés", "clair"),
                Styles.statistique(String.valueOf(gestionnaire.getReservations().size()),
                        "Réservations", "clair"));

        Label note = new Label("Seuls les lots réservés ou collectés sont comptabilisés dans l'impact (RG-05).");
        note.getStyleClass().add("aide-texte");

        VBox corps = new VBox(20,
                Styles.carte("Impact global", principaux),
                Styles.carte("Détail de l'activité", detail),
                note);
        corps.setPadding(new Insets(24));

        VBox racine = new VBox(entete, corps);
        racine.getStyleClass().add("page");
        return racine;
    }
}
