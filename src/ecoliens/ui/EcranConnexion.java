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
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Écran 1 : authentification (BF-01). Redirige selon le profil connecté. */
public class EcranConnexion {

    private static final String[] COMPTES_DEMO = {
        "resto@ecolien.tn", "pizza@ecolien.tn",
        "refuge@ecolien.tn", "spa@ecolien.tn",
        "salah@ecolien.tn", "ferme@ecolien.tn"
    };

    private final Stage stage;
    private final GestionnaireEcoLien gestionnaire;

    public EcranConnexion(Stage stage, GestionnaireEcoLien gestionnaire) {
        this.stage = stage;
        this.gestionnaire = gestionnaire;
    }

    public Parent getView() {
        // --- Panneau gauche : marque et accroche ---
        Label marque = new Label("ECOLIEN");
        marque.getStyleClass().add("marque");
        Label accroche = new Label("Valoriser les invendus alimentaires et biodéchets de nos villes.");
        accroche.getStyleClass().add("accroche");
        accroche.setWrapText(true);
        Label puce1 = new Label("•  Restaurants : publiez vos surplus");
        Label puce2 = new Label("•  Associations animales : récupérez les invendus");
        Label puce3 = new Label("•  Agriculteurs : enrichissez vos sols");
        for (Label puce : new Label[]{puce1, puce2, puce3}) {
            puce.getStyleClass().add("puce");
        }
        VBox gauche = new VBox(16, marque, accroche, puce1, puce2, puce3);
        gauche.getStyleClass().add("connexion-gauche");
        gauche.setAlignment(Pos.CENTER_LEFT);
        gauche.setPrefWidth(400);

        // --- Panneau droit : carte de connexion ---
        Label titre = new Label("Connexion");
        Styles.titre(titre);
        Label sous = new Label("Accédez à votre espace.");
        sous.getStyleClass().add("aide-texte");

        Label lblMail = new Label("Adresse e-mail");
        lblMail.getStyleClass().add("libelle-champ");
        TextField tfEmail = new TextField();
        tfEmail.setPromptText("exemple@ecolien.tn");
        tfEmail.setMaxWidth(Double.MAX_VALUE);

        Label lblMdp = new Label("Mot de passe");
        lblMdp.getStyleClass().add("libelle-champ");
        PasswordField pfMdp = new PasswordField();
        pfMdp.setPromptText("••••");
        pfMdp.setMaxWidth(Double.MAX_VALUE);

        Button btnConnexion = new Button("Se connecter");
        Styles.primaire(btnConnexion);
        btnConnexion.setMaxWidth(Double.MAX_VALUE);
        Label lblMessage = new Label();

        // Comptes de démonstration : un clic remplit l'e-mail et le mot de passe
        Label lblDemo = new Label("Comptes de démonstration (mot de passe : 1234)");
        lblDemo.getStyleClass().add("aide-texte");
        FlowPane comptes = new FlowPane(6, 6);
        for (String email : COMPTES_DEMO) {
            Button b = new Button(email);
            b.getStyleClass().add("bouton-demo");
            b.setOnAction(e -> {
                tfEmail.setText(email);
                pfMdp.setText("1234");
                pfMdp.requestFocus();
            });
            comptes.getChildren().add(b);
        }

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

        VBox carte = new VBox(12, titre, sous, lblMail, tfEmail, lblMdp, pfMdp,
                btnConnexion, lblMessage, lblDemo, comptes);
        carte.getStyleClass().add("carte-connexion");
        carte.setMaxWidth(420);
        carte.setPadding(new Insets(32));

        VBox droite = new VBox(carte);
        droite.getStyleClass().add("connexion-droite");
        droite.setAlignment(Pos.CENTER);
        HBox.setHgrow(droite, Priority.ALWAYS);

        HBox racine = new HBox(gauche, droite);
        HBox.setHgrow(droite, Priority.ALWAYS);
        VBox.setVgrow(racine, Priority.ALWAYS);
        racine.getStyleClass().add("page");
        return racine;
    }
}
