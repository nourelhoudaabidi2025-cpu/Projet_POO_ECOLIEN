package ecoliens.ui;

import ecoliens.model.*;
import ecoliens.service.GestionnaireEcoLien;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Point d'entrée JavaFX : crée le gestionnaire, charge des données de démonstration et affiche la connexion. */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        GestionnaireEcoLien gestionnaire = new GestionnaireEcoLien();
        chargerDonneesDemo(gestionnaire);

        Scene scene = new Scene(new EcranConnexion(stage, gestionnaire).getView(), 1000, 680);
        Styles.appliquer(scene);
        stage.setTitle("ECOLIEN - Valoriser les invendus et biodéchets");
        stage.setMinWidth(900);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();
    }

    private void chargerDonneesDemo(GestionnaireEcoLien g) {
        Restaurant r1 = new Restaurant(1, "Restaurant El Medina", "resto@ecolien.tn", "1234",
                "Tunis", "Rue de la Liberte, Tunis", "MF-001");
        Restaurant r2 = new Restaurant(2, "Pizzeria Ben Arous", "pizza@ecolien.tn", "1234",
                "Ben Arous", "Av. Habib Bourguiba, Ben Arous", "MF-002");
        AssociationAnimale a1 = new AssociationAnimale(3, "Refuge Tunis", "refuge@ecolien.tn", "1234",
                "Tunis", "AGR-001", 50);
        AssociationAnimale a2 = new AssociationAnimale(4, "SPA Ben Arous", "spa@ecolien.tn", "1234",
                "Ben Arous", "AGR-002", 30);
        Agriculteur f1 = new Agriculteur(5, "Ferme Salah", "salah@ecolien.tn", "1234",
                "Tunis", "Maraichage", 12.5);
        Agriculteur f2 = new Agriculteur(6, "Ferme Ben Arous", "ferme@ecolien.tn", "1234",
                "Ben Arous", "Oliviers", 8);

        // Polymorphisme : tous les profils sont ajoutes via le type parent Acteur
        for (Acteur a : new Acteur[]{r1, r2, a1, a2, f1, f2}) {
            g.ajouterActeur(a);
        }

        publier(g, r1, "Pain et viennoiseries invendus", 12, CategorieLot.INVENDU_ALIMENTAIRE);
        publier(g, r1, "Epluchures de legumes", 25, CategorieLot.BIODECHET_COMPOST);
        publier(g, r2, "Riz et pates cuisines sans epices", 8, CategorieLot.INVENDU_ALIMENTAIRE);
        publier(g, r2, "Marc de cafe et fruits abimes", 15, CategorieLot.BIODECHET_COMPOST);
    }

    private void publier(GestionnaireEcoLien g, Restaurant r, String desc, double poids, CategorieLot cat) {
        Lot lot = new Lot(g.prochainIdLot(), desc, poids, cat, true, r);
        g.ajouterLot(lot);
        r.publierLot(lot);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
