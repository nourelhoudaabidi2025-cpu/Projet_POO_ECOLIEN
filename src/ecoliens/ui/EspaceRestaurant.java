package ecoliens.ui;

import ecoliens.model.CategorieLot;
import ecoliens.model.Lot;
import ecoliens.model.Restaurant;
import ecoliens.service.GestionnaireEcoLien;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/** Écran 2 : publication de lots avec checklist sanitaire (BF-02, BF-03) et suivi des lots. */
public class EspaceRestaurant {

    private final Restaurant restaurant;
    private final GestionnaireEcoLien gestionnaire;
    private final Stage stage;

    private Parent racine;
    private TextField tfDescription;
    private TextField tfPoids;
    private ComboBox<CategorieLot> cbCategorie;
    private VBox boxChecklist;
    private final List<CheckBox> cases = new ArrayList<>();
    private ListView<Lot> listeLots;
    private Label lblMessage;

    public EspaceRestaurant(Restaurant restaurant, GestionnaireEcoLien gestionnaire, Stage stage) {
        this.restaurant = restaurant;
        this.gestionnaire = gestionnaire;
        this.stage = stage;
    }

    public Parent getView() {
        Label titre = new Label("Espace Restaurant : " + restaurant.getNom()
                + " (" + restaurant.getZoneGeographique() + ")");
        Styles.titre(titre);

        // --- Formulaire de publication ---
        Label lblForm = new Label("Publier un nouveau lot");
        Styles.sousTitre(lblForm);

        tfDescription = new TextField();
        tfDescription.setPromptText("Description du lot");
        tfPoids = new TextField();
        tfPoids.setPromptText("Poids estime (kg)");

        cbCategorie = new ComboBox<>();
        cbCategorie.getItems().addAll(CategorieLot.values());
        cbCategorie.setValue(CategorieLot.INVENDU_ALIMENTAIRE);
        cbCategorie.setOnAction(e -> construireChecklist());

        Label lblChecklist = new Label("Checklist de tri et de securite sanitaire (obligatoire) :");
        boxChecklist = new VBox(6);
        construireChecklist();

        Button btnPublier = new Button("Publier le lot");
        Styles.primaire(btnPublier);
        btnPublier.setOnAction(e -> publier());

        VBox formulaire = new VBox(8, lblForm, tfDescription, tfPoids, cbCategorie,
                lblChecklist, boxChecklist, btnPublier);
        formulaire.setPadding(new Insets(10));
        formulaire.setStyle("-fx-background-color: white; -fx-background-radius: 8;");
        formulaire.setPrefWidth(340);

        // --- Liste des lots du restaurant ---
        Label lblMesLots = new Label("Mes lots");
        Styles.sousTitre(lblMesLots);
        listeLots = new ListView<>();
        Button btnCollecte = new Button("Marquer le lot selectionne comme collecte");
        Styles.secondaire(btnCollecte);
        btnCollecte.setOnAction(e -> marquerCollecte());

        VBox colonneLots = new VBox(8, lblMesLots, listeLots, btnCollecte);
        VBox.setVgrow(listeLots, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(colonneLots, javafx.scene.layout.Priority.ALWAYS);

        HBox centre = new HBox(16, formulaire, colonneLots);
        VBox.setVgrow(centre, javafx.scene.layout.Priority.ALWAYS);

        // --- Barre du bas ---
        lblMessage = new Label();
        Button btnBilan = new Button("Consulter le bilan d'impact");
        Styles.secondaire(btnBilan);
        btnBilan.setOnAction(e -> stage.getScene().setRoot(
                new EcranBilan(stage, gestionnaire, racine).getView()));
        Button btnDeconnexion = new Button("Se deconnecter");
        Styles.secondaire(btnDeconnexion);
        btnDeconnexion.setOnAction(e -> {
            gestionnaire.deconnecter();
            stage.getScene().setRoot(new EcranConnexion(stage, gestionnaire).getView());
        });
        HBox barre = new HBox(10, btnBilan, btnDeconnexion);

        VBox v = new VBox(12, titre, centre, lblMessage, barre);
        v.setPadding(new Insets(16));
        v.setStyle(Styles.FOND);
        racine = v;

        rafraichir();
        return racine;
    }

    /** Les critères de la checklist dépendent de la catégorie choisie (RG-02). */
    private void construireChecklist() {
        cases.clear();
        boxChecklist.getChildren().clear();
        String[] criteres;
        if (cbCategorie.getValue() == CategorieLot.INVENDU_ALIMENTAIRE) {
            criteres = new String[]{"Aucun produit perime", "Aucune epice nocive", "Aucun os cuit"};
        } else {
            criteres = new String[]{"Aucun plastique", "Aucune huile", "Aucune viande"};
        }
        for (String critere : criteres) {
            CheckBox cb = new CheckBox(critere);
            cases.add(cb);
            boxChecklist.getChildren().add(cb);
        }
    }

    private void publier() {
        String description = tfDescription.getText().trim();
        if (description.isEmpty()) {
            afficher("Veuillez saisir une description.", true);
            return;
        }
        double poids;
        try {
            poids = Double.parseDouble(tfPoids.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            afficher("Poids invalide : saisissez un nombre (kg).", true);
            return;
        }

        boolean conforme = true;
        for (CheckBox cb : cases) {
            conforme = conforme && cb.isSelected();
        }

        try {
            Lot lot = new Lot(gestionnaire.prochainIdLot(), description, poids,
                    cbCategorie.getValue(), conforme, restaurant);
            gestionnaire.ajouterLot(lot);   // RG-02 : rejet si checklist incomplete
            restaurant.publierLot(lot);
            afficher("Lot publie avec le statut DISPONIBLE : " + description, false);
            tfDescription.clear();
            tfPoids.clear();
            construireChecklist();
            rafraichir();
        } catch (IllegalArgumentException ex) {
            afficher(ex.getMessage(), true);
        }
    }

    private void marquerCollecte() {
        Lot lot = listeLots.getSelectionModel().getSelectedItem();
        if (lot == null) {
            afficher("Selectionnez un lot dans la liste.", true);
            return;
        }
        try {
            lot.collecter();
            afficher("Lot #" + lot.getIdLot() + " marque comme collecte.", false);
            rafraichir();
        } catch (IllegalStateException ex) {
            afficher(ex.getMessage(), true);
        }
    }

    private void rafraichir() {
        listeLots.getItems().setAll(gestionnaire.getLotsDuRestaurant(restaurant));
    }

    private void afficher(String texte, boolean erreur) {
        Styles.message(lblMessage, erreur);
        lblMessage.setText(texte);
    }
}
