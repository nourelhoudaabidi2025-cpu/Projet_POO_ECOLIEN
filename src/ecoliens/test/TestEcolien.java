package ecoliens.test;

import ecoliens.model.*;
import ecoliens.service.GestionnaireEcoLien;

/** Tests console des règles de gestion RG-01 à RG-05 et du gestionnaire. */
public class TestEcoLien {

    private static int reussis = 0;
    private static int total = 0;

    private static void verifier(String nom, boolean condition) {
        total++;
        if (condition) reussis++;
        System.out.println((condition ? "[OK]    " : "[ECHEC] ") + nom);
    }

    public static void main(String[] args) {
        Restaurant resto = new Restaurant(10, "Resto Medina", "resto@mail.tn", "1234",
                "Ben Arous", "Rue 1", "MF-1");
        AssociationAnimale asso = new AssociationAnimale(1, "Refuge Tunis", "refuge@mail.tn",
                "1234", "Ben Arous", "AGR-001", 50);
        Agriculteur agri = new Agriculteur(2, "Ferme Salah", "salah@mail.tn",
                "1234", "Ben Arous", "Maraichage", 12.5);

        // Test 1 : creation d'un lot
        Lot pain = new Lot(1, "Pain invendu", 10, CategorieLot.INVENDU_ALIMENTAIRE, true, resto);
        verifier("Creation : statut initial DISPONIBLE", pain.getStatut() == StatutLot.DISPONIBLE);
        verifier("Creation : poids = 10", pain.getPoidsKg() == 10);

        // Test 2 : RG-04 poids invalide
        boolean rejete = false;
        try {
            new Lot(2, "Lot vide", 0, CategorieLot.INVENDU_ALIMENTAIRE, true);
        } catch (IllegalArgumentException e) {
            rejete = true;
        }
        verifier("RG-04 : poids <= 0 rejete", rejete);

        // Test 3 : RG-02 lot non conforme
        Lot mauvais = new Lot(3, "Lot non trie", 5, CategorieLot.INVENDU_ALIMENTAIRE, false, resto);
        verifier("RG-02 : lot non conforme rejete", !mauvais.validerTriSanitaire());
        verifier("RG-02 : lot conforme accepte", pain.validerTriSanitaire());

        // Test 4 : RG-01 filtrage par profil
        Lot compost = new Lot(4, "Epluchures", 20, CategorieLot.BIODECHET_COMPOST, true, resto);
        verifier("RG-01 : association eligible pour invendu", pain.estEligible(asso));
        verifier("RG-01 : association NON eligible pour biodechet", !compost.estEligible(asso));
        verifier("RG-01 : agriculteur eligible pour biodechet", compost.estEligible(agri));
        verifier("RG-01 : agriculteur NON eligible pour invendu", !pain.estEligible(agri));
        verifier("RG-01 : restaurant jamais eligible", !pain.estEligible(resto));

        // Test 5 : gestionnaire - ajout et rejet (RG-02)
        GestionnaireEcoLien g = new GestionnaireEcoLien();
        g.ajouterActeur(resto);
        g.ajouterActeur(asso);
        g.ajouterActeur(agri);
        g.ajouterLot(pain);
        g.ajouterLot(compost);
        boolean refuse = false;
        try {
            g.ajouterLot(mauvais);
        } catch (IllegalArgumentException e) {
            refuse = true;
        }
        verifier("Gestionnaire : lot DISPONIBLE ajoute", g.getLots().size() == 2);
        verifier("Gestionnaire (RG-02) : lot non conforme refuse", refuse && g.getLots().size() == 2);

        // Test 6 : authentification (BF-01)
        verifier("Auth : bons identifiants", g.sAuthentifier("refuge@mail.tn", "1234")
                && g.getActeurConnecte() == asso);
        verifier("Auth : mauvais mot de passe", !g.sAuthentifier("refuge@mail.tn", "xxxx"));

        // Test 7 : filtrage par profil et zone (BF-04)
        verifier("Filtre : asso voit 1 lot (invendu)", g.filtrerLotsEligibles(asso).size() == 1
                && g.filtrerLotsEligibles(asso).get(0) == pain);
        verifier("Filtre : agri voit 1 lot (biodechet)", g.filtrerLotsEligibles(agri).size() == 1);
        Agriculteur agriAilleurs = new Agriculteur(3, "Ferme Nord", "n@mail.tn", "1234",
                "Bizerte", "Olives", 3);
        verifier("Filtre : agriculteur d'une autre zone ne voit rien",
                g.filtrerLotsEligibles(agriAilleurs).isEmpty());

        // Test 8 : RG-03 reservation unique
        Reservation r1 = g.reserverLot(asso, 1);
        verifier("Reservation confirmee, lot RESERVE",
                r1.isConfirmee() && pain.getStatut() == StatutLot.RESERVE);
        boolean bloque = false;
        try {
            g.reserverLot(asso, 1);
        } catch (IllegalStateException e) {
            bloque = true;
        }
        verifier("RG-03 : double reservation bloquee", bloque);
        verifier("Filtre : lot reserve disparait des offres", g.filtrerLotsEligibles(asso).isEmpty());

        boolean nonEligible = false;
        try {
            g.reserverLot(asso, 4);
        } catch (IllegalStateException e) {
            nonEligible = true;
        }
        verifier("RG-01 : asso ne peut pas reserver un biodechet", nonEligible);

        // Test 9 : RG-04 poids verrouille apres reservation
        boolean verrou = false;
        try {
            pain.setPoidsKg(99);
        } catch (IllegalStateException e) {
            verrou = true;
        }
        verifier("RG-04 : poids non modifiable apres reservation", verrou);

        // Test 10 : RG-05 impact
        verifier("Impact CO2 = 10 * 2.5 = 25", r1.calculerBilan() == 25.0);
        verifier("RG-05 : poids valorise lot reserve = 10", pain.getPoidsValorise() == 10);
        verifier("RG-05 : poids valorise lot disponible = 0", compost.getPoidsValorise() == 0);
        verifier("RG-05 : impact global = 25 (seuls lots reserves)", g.calculerImpactGlobal() == 25.0);
        verifier("RG-05 : poids total valorise = 10", g.calculerPoidsTotalValorise() == 10.0);

        // Test 11 : collecte
        pain.collecter();
        verifier("Cycle de vie : RESERVE -> COLLECTE", pain.getStatut() == StatutLot.COLLECTE);
        verifier("RG-05 : lot collecte toujours compte", g.calculerPoidsTotalValorise() == 10.0);

        System.out.println("\nResultat : " + reussis + "/" + total + " tests reussis.");
    }
}
