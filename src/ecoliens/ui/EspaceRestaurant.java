package ecoliens.ui;

import ecoliens.model.CategorieLot;
import ecoliens.model.Lot;
import ecoliens.model.Restaurant;
import ecoliens.model.StatutLot;
import ecoliens.service.GestionnaireEcoLien;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/** Écran 2 : publication de lots avec checklist sanitaire (BF-02, BF-03) et suivi des lots. */
public class EspaceRestaurant {

    private final Restaurant restaurant;
    private final GestionnaireEcoLien gestionnaire;
    private final Stage stage;

    private VBox racine;
    private TextField tfDescription;
    private TextField tfPoids;
    private ToggleButton tbInvendu;
    private ToggleButton tbBiodechet;
    private VBox boxChecklist;
    private final List<CheckBox> cases = new ArrayList<>();
    private ListView<Lot> listeLots;
    private Label lblMessage;
    private VBox statLots;
    private VBox statDisponibles;
    private VBox statKg;

    public EspaceRestaurant(Restaurant restaurant, GestionnaireEcoLien gestionnaire, Stage stage) {
        this.restaurant = restaurant;
        this.gestionnaire = gestionnaire;
        this.stage = stage;
    }

    public Parent getView() {
        // --- Bandeau ---
        Button btnBilan = new Button("Bilan d'impact");
        Styles.secondaire(btnBilan);
        Button btnDeconnexion = new Button("Se déconnecter");
        Styles.secondaire(btnDeconnexion);
        HBox entete = Styles.entete("Espace Restaurant · " + restaurant.getNom(),
                restaurant.getZoneGeographique() + "  |  " + restaurant.getAdresse(), btnBilan, btnDeconnexion);

        // --- Indicateurs ---
        statLots = Styles.statistique("0", "Lots publiés", "vert");
        statDisponibles = Styles.statistique("0", "Lots disponibles", "clair");
        statKg = Styles.statistique("0 kg", "Poids publié", "beige");
        HBox stats = new HBox(14, statLots, statDisponibles, statKg);

        // --- Formulaire de publication (BF-02, BF-03) ---
        Label lblDesc = new Label("Description du lot");
        lblDesc.getStyleClass().add("libelle-champ");
        tfDescription = new TextField();
        tfDescription.setPromptText("Ex. : pain et viennoiseries invendus");

        Label lblPoids = new Label("Poids estimé (kg)");
        lblPoids.getStyleClass().add("libelle-champ");
        tfPoids = new TextField();
        tfPoids.setPromptText("Ex. : 12.5");

        Label lblCat = new Label("Catégorie");
        lblCat.getStyleClass().add("libelle-champ");
        ToggleGroup groupe = new ToggleGroup();
        tbInvendu = new ToggleButton("Invendu alimentaire");
        tbBiodechet = new ToggleButton("Biodéchet compost");
        for (ToggleButton tb : new ToggleButton[]{tbInvendu, tbBiodechet}) {
            tb.setToggleGroup(groupe);
            tb.getStyleClass().add("bouton-toggle");
            tb.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(tb, Priority.ALWAYS);
        }
        tbInvendu.setSelected(true);
        groupe.selectedToggleProperty().addListener((obs, ancien, nouveau) -> {
            if (nouveau == null) {
                ancien.setSelected(true);   // on garde toujours une catégorie choisie
            } else {
                construireChecklist();
            }
        });
        HBox choixCat = new HBox(8, tbInvendu, tbBiodechet);

        Label lblChecklist = new Label("Checklist de tri et de sécurité sanitaire (obligatoire)");
        lblChecklist.getStyleClass().add("libelle-champ");
        boxChecklist = new VBox(6);
        boxChecklist.getStyleClass().add("checklist-box");
        construireChecklist();

        Button btnPublier = new Button("Publier le lot");
        Styles.primaire(btnPublier);
        btnPublier.setMaxWidth(Double.MAX_VALUE);
        btnPublier.setOnAction(e -> publier());

        VBox formulaire = Styles.carte("Publier un nouveau lot",
                lblDesc, tfDescription, lblPoids, tfPoids, lblCat, choixCat,
                lblChecklist, boxChecklist, btnPublier);
        formulaire.setPrefWidth(360);
        formulaire.setMinWidth(340);

        // --- Liste des lots du restaurant ---
        listeLots = new ListView<>();
        Styles.listeFormatee(listeLots,
                Lot::getDescription,
                lot -> Styles.libelleCategorie(lot.getCategorie()) + "  •  "
                        + String.format("%.1f kg", lot.getPoidsKg()) + "  •  "
                        + Styles.libelleStatut(lot.getStatut()));
        VBox.setVgrow(listeLots, Priority.ALWAYS);

        Button btnCollecte = new Button("Marquer comme collecté");
        Styles.secondaire(btnCollecte);
        btnCollecte.setOnAction(e -> marquerCollecte());

        VBox colonneLots = Styles.carte("Mes lots", listeLots, btnCollecte);
        VBox.setVgrow(colonneLots, Priority.ALWAYS);
        HBox.setHgrow(colonneLots, Priority.ALWAYS);

        HBox centre = new HBox(16, formulaire, colonneLots);
        VBox.setVgrow(centre, Priority.ALWAYS);

        // --- Message et actions ---
        lblMessage = new Label();

        btnBilan.setOnAction(e -> stage.getScene().setRoot(
                new EcranBilan(stage, gestionnaire, racine).getView()));
        btnDeconnexion.setOnAction(e -> {
            gestionnaire.deconnecter();
            stage.getScene().setRoot(new EcranConnexion(stage, gestionnaire).getView());
        });

        VBox corps = new VBox(16, stats, centre, lblMessage);
        corps.setPadding(new Insets(20, 24, 8, 24));
        VBox.setVgrow(centre, Priority.ALWAYS);

        racine = new VBox(entete, corps);
        racine.getStyleClass().add("page");
        VBox.setVgrow(corps, Priority.ALWAYS);

        rafraichir();
        return racine;
    }

    private CategorieLot categorieChoisie() {
        return tbBiodechet.isSelected() ? CategorieLot.BIODECHET_COMPOST : CategorieLot.INVENDU_ALIMENTAIRE;
    }

    /** Les critères de la checklist dépendent de la catégorie choisie (RG-02). */
    private void construireChecklist() {
        cases.clear();
        boxChecklist.getChildren().clear();
        String[] criteres;
        if (categorieChoisie() == CategorieLot.INVENDU_ALIMENTAIRE) {
            criteres = new String[]{"Aucun produit périmé", "Aucune épice nocive", "Aucun os cuit"};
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
                    categorieChoisie(), conforme, restaurant);
            gestionnaire.ajouterLot(lot);   // RG-02 : rejet si checklist incomplète
            restaurant.publierLot(lot);
            afficher("Lot publié avec le statut DISPONIBLE : " + description, false);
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
            afficher("Sélectionnez un lot dans la liste.", true);
            return;
        }
        try {
            lot.collecter();
            afficher("Lot #" + lot.getIdLot() + " marqué comme collecté.", false);
            rafraichir();
        } catch (IllegalStateException ex) {
            afficher(ex.getMessage(), true);
        }
    }

    private void rafraichir() {
        List<Lot> mesLots = gestionnaire.getLotsDuRestaurant(restaurant);
        listeLots.getItems().setAll(mesLots);

        long disponibles = mesLots.stream().filter(l -> l.getStatut() == StatutLot.DISPONIBLE).count();
        double kg = mesLots.stream().mapToDouble(Lot::getPoidsKg).sum();
        Styles.majStatistique(statLots, String.valueOf(mesLots.size()));
        Styles.majStatistique(statDisponibles, String.valueOf(disponibles));
        Styles.majStatistique(statKg, String.format("%.1f kg", kg));
    }

    private void afficher(String texte, boolean erreur) {
        Styles.message(lblMessage, erreur);
        lblMessage.setText(texte);
    }
}
