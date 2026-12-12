package ecoliens.ui;

import ecoliens.model.Beneficiaire;
import ecoliens.model.Lot;
import ecoliens.model.StatutLot;
import ecoliens.service.GestionnaireEcoLien;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class EspaceBeneficiaire {

    private Beneficiaire beneficiaire;
    private GestionnaireEcoLien gestionnaire;
    private List<Lot> lotsReserves = new ArrayList<>();

    private Label lblProfil;
    private ListView<Lot> listeLots;
    private Button btnReserver;
    private Label lblMessage;
    private Label lblImpact;

    public EspaceBeneficiaire(Beneficiaire beneficiaire, GestionnaireEcoLien gestionnaire) {
        this.beneficiaire = beneficiaire;
        this.gestionnaire = gestionnaire;
    }

    public Parent getView() {
        String nomBeneficiaire = (beneficiaire != null && beneficiaire.getNom() != null)
                ? beneficiaire.getNom()
                : "Bénéficiaire";
        String zone = (beneficiaire != null && beneficiaire.getZoneGeographique() != null)
                ? " (" + beneficiaire.getZoneGeographique() + ")"
                : "";

        lblProfil = new Label("Espace Bénéficiaire : " + nomBeneficiaire + zone);
        listeLots = new ListView<>();
        btnReserver = new Button("Réserver le lot sélectionné");
        lblMessage = new Label("");
        lblImpact = new Label("");

        btnReserver.setOnAction(e -> reserverLotSelectionne());

        rafraichirDonnees();
        mettreAJourImpact();

        VBox racine = new VBox(12);
        racine.setPadding(new Insets(16));
        racine.getChildren().addAll(lblProfil, listeLots, btnReserver, lblMessage, lblImpact);
        return racine;
    }

    private void reserverLotSelectionne() {
        Lot lotSelectionne = listeLots.getSelectionModel().getSelectedItem();
        if (lotSelectionne == null) {
            lblMessage.setText("Veuillez sélectionner un lot avant de réserver.");
            return;
        }

        try {
            lotSelectionne.reserver();
            if (!lotsReserves.contains(lotSelectionne)) {
                lotsReserves.add(lotSelectionne);
            }
            lblMessage.setText("Réservation confirmée : " + lotSelectionne.getDescription());
            rafraichirDonnees();
            mettreAJourImpact();
        } catch (IllegalStateException | IllegalArgumentException ex) {
            lblMessage.setText("Erreur : " + ex.getMessage());
        }
    }

    private void rafraichirDonnees() {
        listeLots.getItems().clear();
        if (gestionnaire == null) {
            return;
        }
        for (Lot lot : gestionnaire.getLotsDisponibles()) {
            if (lot != null && lot.getStatut() == StatutLot.DISPONIBLE) {
                if (beneficiaire == null || lot.estEligible(beneficiaire)) {
                    listeLots.getItems().add(lot);
                }
            }
        }
    }

    private void mettreAJourImpact() {
        double totalKg = 0.0;
        double totalCO2 = 0.0;
        for (Lot lot : lotsReserves) {
            totalKg += lot.getPoidsValorise();
            totalCO2 += lot.calculerImpactCO2();
        }
        lblImpact.setText(String.format(
                "Impact écologique : %.2f kg valorisés | %.2f kg CO2 évité",
                totalKg, totalCO2
        ));
    }
}