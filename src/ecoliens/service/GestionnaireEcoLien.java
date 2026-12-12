
package ecoliens.service;

import ecoliens.model.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class GestionnaireEcoLien {

    // Les trois listes principales
    private List<Acteur> acteurs;
    private List<Lot> lots;
    private List<Reservation> reservations;

    // Constructeur
    public GestionnaireEcoLien() {
        acteurs = new ArrayList<>();
        lots = new ArrayList<>();
        reservations = new ArrayList<>();
    }

    // Ajouter un acteur
    public void ajouterActeur(Acteur acteur) {
        if (acteur != null) {
            acteurs.add(acteur);
        }
    }

    // Ajouter un lot
    public boolean ajouterLot(Lot lot) {

        if (lot == null) {
            return false;
        }

        // RG-04 : le poids doit être positif
        if (lot.getPoidsValorise() <= 0) {
            return false;
        }

        // RG-02 : vérifier la conformité sanitaire
        if (!lot.verifierConformiteSanitaire()) {
            return false;
        }

        // RG-03 : un nouveau lot est disponible
        lot.setStatut(StatutLot.DISPONIBLE);

        lots.add(lot);

        return true;
    }

    // Rechercher un lot par son identifiant
    public Lot rechercherLot(int idLot) {

        for (Lot lot : lots) {

            if (lot.getIdLot() == idLot) {
                return lot;
            }
        }

        return null;
    }

    // Filtrer les lots éligibles
    public List<Lot> filtrerLotsEligibles(
            Beneficiaire beneficiaire) {

        List<Lot> resultats = new ArrayList<>();

        if (beneficiaire == null) {
            return resultats;
        }

        for (Lot lot : lots) {

            // Vérifier la disponibilité
            boolean disponible =
                    lot.getStatut() == StatutLot.DISPONIBLE;

            // Vérifier la catégorie autorisée (RG-01)
            boolean eligible =
                    beneficiaire.estEligiblePourLot(
                            lot.getCategorie());

            // Vérifier la conformité sanitaire (RG-02)
            boolean conforme =
                    lot.verifierConformiteSanitaire();

            // Vérifier les conditions d'éligibilité
            if (disponible && eligible && conforme
                    && lot.estEligible(beneficiaire)) {

                resultats.add(lot);
            }
        }

        return resultats;
    }

    // Réserver un lot
    public Reservation reserverLot(
            Beneficiaire beneficiaire, int idLot) {

        if (beneficiaire == null) {
            return null;
        }

        Lot lot = rechercherLot(idLot);

        if (lot == null) {
            return null;
        }

        // Vérifier si le lot est disponible
        if (lot.getStatut() != StatutLot.DISPONIBLE) {
            return null;
        }

        // Vérifier l'éligibilité du bénéficiaire
        if (!beneficiaire.estEligiblePourLot(
                lot.getCategorie())) {
            return null;
        }

        // Vérifier la conformité sanitaire
        if (!lot.verifierConformiteSanitaire()) {
            return null;
        }

        // Vérifier le poids
        if (lot.getPoidsValorise() <= 0) {
            return null;
        }

        // Vérifier l'éligibilité du lot
        if (!lot.estEligible(beneficiaire)) {
            return null;
        }

        // Créer une réservation
        int idReservation = reservations.size() + 1;

        Reservation reservation = new Reservation(
                idReservation,
                LocalDate.now(),
                beneficiaire,
                lot
        );

        // Valider la réservation
        reservation.validerReservation();

        // Changer le statut du lot
        lot.setStatut(StatutLot.RESERVE);

        // Ajouter la réservation
        reservations.add(reservation);

        return reservation;
    }

    // Calculer l'impact écologique global
    public double calculerImpactGlobal() {

        double impactTotal = 0;

        for (Lot lot : lots) {

            if (lot.getStatut() == StatutLot.RESERVE
                    || lot.getStatut() == StatutLot.COLLECTE) {

                impactTotal += lot.calculerImpactCO2();
            }
        }

        return impactTotal;
    }

    // Calculer le poids total valorisé
    public double calculerPoidsTotalValorise() {

        double poidsTotal = 0;

        for (Lot lot : lots) {

            if (lot.getStatut() == StatutLot.RESERVE
                    || lot.getStatut() == StatutLot.COLLECTE) {

                poidsTotal += lot.getPoidsValorise();
            }
        }

        return poidsTotal;
    }

    // Afficher le bilan écologique
    public void afficherBilanEcologique() {

        System.out.println("===== BILAN ECOLOGIQUE =====");

        System.out.println(
                "Poids total valorise : "
                        + calculerPoidsTotalValorise() + " kg");

        System.out.println(
                "CO2 evite : "
                        + calculerImpactGlobal() + " kg");

        System.out.println("============================");
    }

    // Getters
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
