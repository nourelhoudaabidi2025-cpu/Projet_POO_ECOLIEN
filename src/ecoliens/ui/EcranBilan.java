package ecoliens.ui;

import ecoliens.model.Lot;
import ecoliens.model.StatutLot;
import ecoliens.service.GestionnaireEcoLien;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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

        Label titre = new Label("Bilan d'impact ecologique - ECOLIEN");
        Styles.titre(titre);

        Label poids = new Label(String.format("Masse totale valorisee : %.2f kg",
                gestionnaire.calculerPoidsTotalValorise()));
        Label co2 = new Label(String.format("CO2 evite (estimation) : %.2f kg",
                gestionnaire.calculerImpactGlobal()));
        poids.setStyle("-fx-font-size: 18px;");
        co2.setStyle("-fx-font-size: 18px;");

        Label detail = new Label("Lots disponibles : " + disponibles
                + "   |   reserves : " + reserves
                + "   |   collectes : " + collectes
                + "   |   reservations : " + gestionnaire.getReservations().size());
        Label note = new Label("Seuls les lots reserves ou collectes sont comptabilises (RG-05).");
        note.setStyle("-fx-text-fill: #666666;");

        Button btnRetour = new Button("Retour");
        Styles.primaire(btnRetour);
        btnRetour.setOnAction(e -> stage.getScene().setRoot(retour));

        VBox v = new VBox(16, titre, poids, co2, detail, note, btnRetour);
        v.setPadding(new Insets(30));
        v.setStyle(Styles.FOND);
        return v;
    }
}
