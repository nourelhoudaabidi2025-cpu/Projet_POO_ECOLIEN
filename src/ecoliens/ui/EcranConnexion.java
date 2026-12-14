package ecoliens.ui;

import ecoliens.model.Acteur;
import ecoliens.model.Beneficiaire;
import ecoliens.model.Restaurant;
import ecoliens.service.GestionnaireEcoLien;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Écran 1 : authentification (BF-01). Redirige selon le profil connecté. */
public class EcranConnexion {

    private final Stage stage;
    private final GestionnaireEcoLien gestionnaire;

    public EcranConnexion(Stage stage, GestionnaireEcoLien gestionnaire) {
        this.stage = stage;
        this.gestionnaire = gestionnaire;
    }

    public Parent getView() {
        Label titre = new Label("ECOLIEN");
        titre.setStyle("-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: " + Styles.VERT + ";");
        Label slogan = new Label("Valoriser les invendus alimentaires et biodechets de nos villes");

        TextField tfEmail = new TextField();
        tfEmail.setPromptText("Adresse e-mail");
        tfEmail.setMaxWidth(320);
        PasswordField pfMdp = new PasswordField();
        pfMdp.setPromptText("Mot de passe");
        pfMdp.setMaxWidth(320);

        Button btnConnexion = new Button("Se connecter");
        Styles.primaire(btnConnexion);
        Label lblMessage = new Label();

        Label aide = new Label("Comptes de demonstration (mot de passe 1234) :\n"
                + "resto@ecolien.tn  |  refuge@ecolien.tn  |  salah@ecolien.tn\n"
                + "pizza@ecolien.tn  |  spa@ecolien.tn  |  ferme@ecolien.tn");
        aide.setStyle("-fx-text-fill: #666666; -fx-font-size: 11px;");

        Runnable connecter = () -> {
            if (gestionnaire.sAuthentifier(tfEmail.getText().trim(), pfMdp.getText())) {
                Acteur acteur = gestionnaire.getActeurConnecte();
                Parent suivant;
                if (acteur instanceof Restaurant) {
                    suivant = new EspaceRestaurant((Restaurant) acteur, gestionnaire, stage).getView();
                } else {
                    suivant = new EspaceBeneficiaire((Beneficiaire) acteur, gestionnaire, stage).getView();
                }
                stage.getScene().setRoot(suivant);
            } else {
                Styles.message(lblMessage, true);
                lblMessage.setText("E-mail ou mot de passe incorrect.");
            }
        };
        btnConnexion.setOnAction(e -> connecter.run());
        pfMdp.setOnAction(e -> connecter.run());

        VBox racine = new VBox(14, titre, slogan, tfEmail, pfMdp, btnConnexion, lblMessage, aide);
        racine.setAlignment(Pos.CENTER);
        racine.setPadding(new Insets(30));
        racine.setStyle(Styles.FOND);
        return racine;
    }
}
