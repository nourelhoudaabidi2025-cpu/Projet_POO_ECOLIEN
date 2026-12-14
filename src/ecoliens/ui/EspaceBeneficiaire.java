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

import java.util.List;

/** Écran 3 : consultation des lots éligibles (BF-04) et réservation (BF-05). */
public class EspaceBeneficiaire {

    private final Beneficiaire beneficiaire;
    private final GestionnaireEcoLien gestionnaire;
    private final Stage stage;

    private VBox racine;
    private ListView<Lot> listeLots;
    private ListView<Reservation> listeReservations;
    private Label lblMessage;
    private VBox statEligibles;
    private VBox statReservations;
    private VBox statKg;
    private VBox statCo2;

    public EspaceBeneficiaire(Beneficiaire beneficiaire, GestionnaireEcoLien gestionnaire, Stage stage) {
        this.beneficiaire = beneficiaire;
        this.gestionnaire = gestionnaire;
        this.stage = stage;
    }

    public Parent getView() {
        // --- Bandeau ---
        Button btnBilan = new Button("Bilan d'impact global");
        Styles.secondaire(btnBilan);
        Button btnDeconnexion = new Button("Se déconnecter");
        Styles.secondaire(btnDeconnexion);
        HBox entete = Styles.entete("Espace " + beneficiaire.getTypeProfil() + " · " + beneficiaire.getNom(),
                beneficiaire.getZoneGeographique(), btnBilan, btnDeconnexion);

        // --- Indicateurs ---
        statEligibles = Styles.statistique("0", "Lots éligibles", "clair");
        statReservations = Styles.statistique("0", "Mes réservations", "clair");
        statKg = Styles.statistique("0 kg", "Kg valorisés", "vert");
        statCo2 = Styles.statistique("0 kg", "CO₂ évité", "beige");
        HBox stats = new HBox(14, statEligibles, statReservations, statKg, statCo2);

        // --- Lots disponibles (BF-04) et réservation (BF-05) ---
        listeLots = new ListView<>();
        Styles.listeFormatee(listeLots,
                Lot::getDescription,
                lot -> Styles.libelleCategorie(lot.getCategorie()) + "  •  "
                        + String.format("%.1f kg", lot.getPoidsKg()) + "  •  "
                        + lot.getRestaurant().getNom() + " (" + lot.getRestaurant().getZoneGeographique() + ")");
        VBox.setVgrow(listeLots, Priority.ALWAYS);

        Button btnReserver = new Button("Réserver le lot sélectionné");
        Styles.primaire(btnReserver);
        btnReserver.setMaxWidth(Double.MAX_VALUE);
        btnReserver.setOnAction(e -> reserverLotSelectionne());

        VBox colLots = Styles.carte("Lots disponibles pour mon profil et ma zone", listeLots, btnReserver);
        VBox.setVgrow(colLots, Priority.ALWAYS);
        HBox.setHgrow(colLots, Priority.ALWAYS);

        // --- Mes réservations ---
        listeReservations = new ListView<>();
        Styles.listeFormatee(listeReservations,
                r -> "Réservation #" + r.getIdReservation() + "  •  " + r.getLot().getDescription(),
                r -> r.getDateReservation() + "  •  " + String.format("%.1f kg", r.getLot().getPoidsKg())
                        + "  •  " + Styles.libelleStatut(r.getLot().getStatut()));
        VBox.setVgrow(listeReservations, Priority.ALWAYS);

        VBox colRes = Styles.carte("Mes réservations", listeReservations);
        VBox.setVgrow(colRes, Priority.ALWAYS);
        HBox.setHgrow(colRes, Priority.ALWAYS);

        HBox centre = new HBox(16, colLots, colRes);
        VBox.setVgrow(centre, Priority.ALWAYS);

        lblMessage = new Label();

        btnBilan.setOnAction(e -> stage.getScene().setRoot(
                new EcranBilan(stage, gestionnaire, racine).getView()));
        btnDeconnexion.setOnAction(e -> {
            gestionnaire.deconnecter();
            stage.getScene().setRoot(new EcranConnexion(stage, gestionnaire).getView());
        });

        VBox corps = new VBox(16, stats, centre, lblMessage);
        corps.setPadding(new Insets(20, 24, 8, 24));
        VBox.setVgrow(corps, Priority.ALWAYS);

        racine = new VBox(entete, corps);
        racine.getStyleClass().add("page");
        VBox.setVgrow(corps, Priority.ALWAYS);

        rafraichirDonnees();
        return racine;
    }

    private void reserverLotSelectionne() {
        Lot lot = listeLots.getSelectionModel().getSelectedItem();
        if (lot == null) {
            afficher("Veuillez sélectionner un lot avant de réserver.", true);
            return;
        }
        try {
            Reservation r = gestionnaire.reserverLot(beneficiaire, lot.getIdLot());
            afficher("Réservation #" + r.getIdReservation() + " confirmée : " + lot.getDescription(), false);
        } catch (IllegalStateException | IllegalArgumentException ex) {
            afficher("Erreur : " + ex.getMessage(), true);
        }
        rafraichirDonnees();
    }

    private void rafraichirDonnees() {
        List<Lot> eligibles = gestionnaire.filtrerLotsEligibles(beneficiaire);
        List<Reservation> mesReservations = gestionnaire.getReservationsDe(beneficiaire);
        listeLots.getItems().setAll(eligibles);
        listeReservations.getItems().setAll(mesReservations);

        double kg = 0;
        double co2 = 0;
        for (Reservation r : mesReservations) {
            kg += r.getLot().getPoidsValorise();
            co2 += r.calculerBilan();
        }
        Styles.majStatistique(statEligibles, String.valueOf(eligibles.size()));
        Styles.majStatistique(statReservations, String.valueOf(mesReservations.size()));
        Styles.majStatistique(statKg, String.format("%.1f kg", kg));
        Styles.majStatistique(statCo2, String.format("%.1f kg", co2));
    }

    private void afficher(String texte, boolean erreur) {
        Styles.message(lblMessage, erreur);
        lblMessage.setText(texte);
    }
}
