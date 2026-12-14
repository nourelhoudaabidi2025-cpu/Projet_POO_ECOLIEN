package ecoliens.ui;

import ecoliens.model.Beneficiaire;
import ecoliens.model.Lot;
import ecoliens.model.Reservation;
import ecoliens.service.GestionnaireEcoLien;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Écran 3 : consultation des lots éligibles (BF-04) et réservation (BF-05). */
public class EspaceBeneficiaire {

    private final Beneficiaire beneficiaire;
    private final GestionnaireEcoLien gestionnaire;
    private final Stage stage;

    private Parent racine;
    private ListView<Lot> listeLots;
    private ListView<Reservation> listeReservations;
    private Label lblMessage;
    private Label lblImpact;

    public EspaceBeneficiaire(Beneficiaire beneficiaire, GestionnaireEcoLien gestionnaire, Stage stage) {
        this.beneficiaire = beneficiaire;
        this.gestionnaire = gestionnaire;
        this.stage = stage;
    }

    public Parent getView() {
        Label lblProfil = new Label("Espace " + beneficiaire.getTypeProfil() + " : " + beneficiaire.getNom()
                + " (" + beneficiaire.getZoneGeographique() + ")");
        Styles.titre(lblProfil);

        Label lblLots = new Label("Lots disponibles pour mon profil et ma zone");
        Styles.sousTitre(lblLots);
        listeLots = new ListView<>();
        Button btnReserver = new Button("Reserver le lot selectionne");
        Styles.primaire(btnReserver);
        btnReserver.setOnAction(e -> reserverLotSelectionne());
        VBox colLots = new VBox(8, lblLots, listeLots, btnReserver);
        VBox.setVgrow(listeLots, Priority.ALWAYS);
        HBox.setHgrow(colLots, Priority.ALWAYS);

        Label lblRes = new Label("Mes reservations");
        Styles.sousTitre(lblRes);
        listeReservations = new ListView<>();
        VBox colRes = new VBox(8, lblRes, listeReservations);
        VBox.setVgrow(listeReservations, Priority.ALWAYS);
        HBox.setHgrow(colRes, Priority.ALWAYS);

        HBox centre = new HBox(16, colLots, colRes);
        VBox.setVgrow(centre, Priority.ALWAYS);

        lblMessage = new Label();
        lblImpact = new Label();

        Button btnBilan = new Button("Consulter le bilan d'impact global");
        Styles.secondaire(btnBilan);
        btnBilan.setOnAction(e -> stage.getScene().setRoot(
                new EcranBilan(stage, gestionnaire, racine).getView()));
        Button btnDeconnexion = new Button("Se deconnecter");
        Styles.secondaire(btnDeconnexion);
        btnDeconnexion.setOnAction(e -> {
            gestionnaire.deconnecter();
            stage.getScene().setRoot(new EcranConnexion(stage, gestionnaire).getView());
        });

        VBox v = new VBox(12, lblProfil, centre, lblMessage, lblImpact, new HBox(10, btnBilan, btnDeconnexion));
        v.setPadding(new Insets(16));
        v.setStyle(Styles.FOND);
        racine = v;

        rafraichirDonnees();
        return racine;
    }

    private void reserverLotSelectionne() {
        Lot lot = listeLots.getSelectionModel().getSelectedItem();
        if (lot == null) {
            afficher("Veuillez selectionner un lot avant de reserver.", true);
            return;
        }
        try {
            Reservation r = gestionnaire.reserverLot(beneficiaire, lot.getIdLot());
            afficher("Reservation #" + r.getIdReservation() + " confirmee : " + lot.getDescription(), false);
            rafraichirDonnees();
        } catch (IllegalStateException | IllegalArgumentException ex) {
            afficher("Erreur : " + ex.getMessage(), true);
            rafraichirDonnees();
        }
    }

    private void rafraichirDonnees() {
        listeLots.getItems().setAll(gestionnaire.filtrerLotsEligibles(beneficiaire));
        listeReservations.getItems().setAll(gestionnaire.getReservationsDe(beneficiaire));

        double kg = 0;
        double co2 = 0;
        for (Reservation r : gestionnaire.getReservationsDe(beneficiaire)) {
            kg += r.getLot().getPoidsValorise();
            co2 += r.calculerBilan();
        }
        lblImpact.setText(String.format("Ma contribution : %.2f kg valorises | %.2f kg de CO2 evites", kg, co2));
    }

    private void afficher(String texte, boolean erreur) {
        Styles.message(lblMessage, erreur);
        lblMessage.setText(texte);
    }
}
