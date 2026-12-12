package ecoliens.ui;

import ecoliens.model.Beneficiaire;
import ecoliens.model.Lot;
import ecoliens.service.GestionnaireEcoLien;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;

public class EspaceBeneficiaire {

    private Beneficiaire beneficiaire;
    private GestionnaireEcoLien gestionnaire;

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
        lblProfil = new Label("Espace Bénéficiaire");
        listeLots = new ListView<>();
        btnReserver = new Button("Réserver le lot sélectionné");
        lblMessage = new Label("");
        lblImpact = new Label("Impact écologique : 0.0 kg | 0.0 kg CO2 évité");

        VBox racine = new VBox(12);
        racine.getChildren().addAll(lblProfil, listeLots, btnReserver, lblMessage, lblImpact);
        return racine;
    }
}
