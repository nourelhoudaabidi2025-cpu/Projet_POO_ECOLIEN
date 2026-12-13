
package ecoliens.service;

import ecoliens.model.*;
import ecoliens.interfaces.Impactable;

import java.util.ArrayList;
import java.util.List;

public class GestionnaireEcoLien {

    private List<Acteur> acteurs;
    private List<Lot> lots;
    private List<Reservation> reservations;


    private Acteur acteurConnecte;

    // Constructeur
    public GestionnaireEcoLien() {
        acteurs = new ArrayList<>();
        lots = new ArrayList<>();
        reservations = new ArrayList<>();
        acteurConnecte = null;
    }

    // Ajouter un acteur
    public void ajouterActeur(Acteur acteur) {

        if (acteur == null) {
            throw new IllegalArgumentException(
                    "L'acteur ne peut pas etre null."
            );
        }

        acteurs.add(acteur);
    }

    // Authentification
    public boolean sAuthentifier(String email, String mdp) {

        if (email == null || mdp == null) {
            return false;
        }

        for (Acteur acteur : acteurs) {

            if (acteur.sAuthentifier(email, mdp)) {
                acteurConnecte = acteur;
                return true;
            }
        }

        return false;
    }

    public Acteur getActeurConnecte() {
        return acteurConnecte;
    }


    public void deconnecter() {
        acteurConnecte = null;
    }


    public int prochainIdLot() {

        int max = 0;

        for (Lot lot : lots) {

            if (lot.getIdLot() > max) {
                max = lot.getIdLot();
            }
        }

        return max + 1;
    }

    public void ajouterLot(Lot lot) {

        if (lot == null) {
            throw new IllegalArgumentException(
                    "Le lot est obligatoire."
            );
        }

        if (rechercherLot(lot.getIdLot()) != null) {
            throw new IllegalArgumentException(
                    "Ce lot existe deja."
            );
        }


        if (!lot.verifierConformiteSanitaire()) {
            throw new IllegalArgumentException(
                    "Le lot n'est pas conforme sanitairement."
            );
        }

        lots.add(lot);
    }

    public Lot rechercherLot(int idLot) {

        for (Lot lot : lots) {

            if (lot.getIdLot() == idLot) {
                return lot;
            }
        }

        return null;
    }


    public List<Lot> getLotsDuRestaurant(
            Restaurant restaurant) {

        List<Lot> resultat = new ArrayList<>();

        if (restaurant == null) {
            return resultat;
        }

        for (Lot lot : lots) {

            if (lot.getRestaurant() == restaurant) {
                resultat.add(lot);
            }
        }

        return resultat;
    }


    public List<Lot> filtrerLotsEligibles(
            Beneficiaire beneficiaire) {

        List<Lot> resultats = new ArrayList<>();

        if (beneficiaire == null) {
            return resultats;
        }

        for (Lot lot : lots) {


            boolean disponible =
                    lot.getStatut() == StatutLot.DISPONIBLE;


            boolean eligible =
                    beneficiaire.estEligiblePourLot(
                            lot.getCategorie()
                    );

            boolean conforme =
                    lot.verifierConformiteSanitaire();


            boolean memeZone =
                    lot.estDansZone(beneficiaire);


            if (disponible && eligible && conforme
                    && memeZone
                    && lot.estEligible(beneficiaire)) {

                resultats.add(lot);
            }
        }

        return resultats;
    }

    public Reservation reserverLot(
            Beneficiaire beneficiaire, int idLot) {

        if (beneficiaire == null) {
            throw new IllegalArgumentException(
                    "Le beneficiaire est obligatoire."
            );
        }


        Lot lot = rechercherLot(idLot);

        if (lot == null) {
            throw new IllegalArgumentException(
                    "Lot introuvable."
            );
        }

        // Vérifier la disponibilité
        if (lot.getStatut() != StatutLot.DISPONIBLE) {
            throw new IllegalStateException(
                    "Ce lot n'est pas disponible."
            );
        }


        if (!beneficiaire.estEligiblePourLot(
                lot.getCategorie())) {

            throw new IllegalArgumentException(
                    "Beneficiaire non eligible pour cette categorie."
            );
        }

        // Vérifier la conformité sanitaire
        if (!lot.verifierConformiteSanitaire()) {
            throw new IllegalArgumentException(
                    "Le lot n'est pas conforme sanitairement."
            );
        }

        if (!lot.estDansZone(beneficiaire)) {
            throw new IllegalArgumentException(
                    "Le lot n'est pas dans votre zone."
            );
        }


        if (!lot.estEligible(beneficiaire)) {
            throw new IllegalArgumentException(
                    "Les conditions d'eligibilite ne sont pas respectees."
            );
        }

        // Créer une réservation
        int idReservation = reservations.size() + 1;

        Reservation reservation = new Reservation(
                idReservation,
                beneficiaire,
                lot
        );

        // Valider la réservation

        reservation.validerReservation();


        reservations.add(reservation);

        return reservation;
    }

    // Récupérer les réservations d'un bénéficiaire
    public List<Reservation> getReservationsDe(
            Beneficiaire beneficiaire) {

        List<Reservation> resultat = new ArrayList<>();

        if (beneficiaire == null) {
            return resultat;
        }

        for (Reservation reservation : reservations) {

            if (reservation.getBeneficiaire() == beneficiaire) {
                resultat.add(reservation);
            }
        }

        return resultat;
    }

    public double calculerImpactGlobal() {

        double impactTotal = 0;

        for (Lot lot : lots) {

            if (lot.getStatut() == StatutLot.RESERVE
                    || lot.getStatut() == StatutLot.COLLECTE) {

                Impactable impactable = (Impactable) lot;

                impactTotal += impactable.calculerImpactCO2();
            }
        }

        return impactTotal;
    }


    public double calculerPoidsTotalValorise() {

        double poidsTotal = 0;

        for (Lot lot : lots) {

            if (lot.getStatut() == StatutLot.RESERVE
                    || lot.getStatut() == StatutLot.COLLECTE) {

                Impactable impactable = (Impactable) lot;

                poidsTotal += impactable.getPoidsValorise();
            }
        }

        return poidsTotal;
    }


    public void afficherBilanEcologique() {

        System.out.println("===== BILAN ECOLOGIQUE =====");

        System.out.println(
                "Poids total valorise : "
                        + calculerPoidsTotalValorise() + " kg"
        );

        System.out.println(
                "CO2 evite : "
                        + calculerImpactGlobal() + " kg"
        );

        System.out.println("============================");
    }


    public List<Acteur> getActeurs() {
        return acteurs;
    }

    public List<Lot> getLots() {
        return lots;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }
}
