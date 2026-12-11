package ecoliens.test;

import ecoliens.model.*;

public class TestEcoLien {

    private static int reussis = 0;
    private static int total = 0;

    private static void verifier(String nom, boolean condition) {
        total++;
        if (condition) reussis++;
        System.out.println((condition ? "[OK]    " : "[ECHEC] ") + nom);
    }

    public static void main(String[] args) {
        AssociationAnimale asso = new AssociationAnimale(1, "Refuge Tunis", "refuge@mail.tn",
                "1234", "Ben Arous", "AGR-001", 50);
        Agriculteur agri = new Agriculteur(2, "Ferme Salah", "salah@mail.tn",
                "1234", "Ben Arous", "Maraichage", 12.5);

        // Test 1 : creation d'un lot
        Lot pain = new Lot(1, "Pain invendu", 10, CategorieLot.INVENDU_ALIMENTAIRE, true);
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
        Lot mauvais = new Lot(3, "Lot non trie", 5, CategorieLot.INVENDU_ALIMENTAIRE, false);
        verifier("RG-02 : lot non conforme rejete", !mauvais.validerTriSanitaire());
        verifier("RG-02 : lot conforme accepte", pain.validerTriSanitaire());

        // Test 4 : RG-01 filtrage par profil
        Lot compost = new Lot(4, "Epluchures", 20, CategorieLot.BIODECHET_COMPOST, true);
        verifier("RG-01 : association eligible pour invendu", pain.estEligible(asso));
        verifier("RG-01 : association NON eligible pour biodechet", !compost.estEligible(asso));
        verifier("RG-01 : agriculteur eligible pour biodechet", compost.estEligible(agri));
        verifier("RG-01 : agriculteur NON eligible pour invendu", !pain.estEligible(agri));

        // Test 5 : RG-03 double reservation
        Reservation r1 = new Reservation(1, asso, pain);
        r1.validerReservation();
        verifier("Reservation confirmee, lot RESERVE",
                r1.isConfirmee() && pain.getStatut() == StatutLot.RESERVE);
        boolean bloque = false;
        try {
            new Reservation(2, asso, pain).validerReservation();
        } catch (IllegalStateException e) {
            bloque = true;
        }
        verifier("RG-03 : double reservation bloquee", bloque);

        // Test 6 : impact et poids valorise (RG-05)
        verifier("Impact CO2 = 10 * 2.5 = 25", r1.calculerBilan() == 25.0);
        verifier("RG-05 : poids valorise lot reserve = 10", pain.getPoidsValorise() == 10);
        verifier("RG-05 : poids valorise lot disponible = 0", compost.getPoidsValorise() == 0);

        System.out.println("\nResultat : " + reussis + "/" + total + " tests reussis.");
    }
}
