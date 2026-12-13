
package ecoliens.service;

import ecoliens.model.*;
import ecoliens.interfaces.Impactable;

import java.util.ArrayList;
import java.util.List;

public class GestionnaireEcoLien {

    private List<Acteur> acteurs;
    private List<Lot> lots;
    private List<Reservation> reservations;

    // Acteur connecté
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

    // Retourner l'acteur connecté
    public Acteur getActeurConnecte() {
        return acteurConnecte;
    }

    // Déconnexion
    public void deconnecter() {
        acteurConnecte = null;
    }

    // Générer le prochain identifiant du lot
    public int prochainIdLot() {

        int max = 0;

        for (Lot lot : lots) {

            if (lot.getIdLot() > max) {
                max = lot.getIdLot();
            }
        }

        return max + 1;
    }

    // Ajouter un lot
    public void ajouterLot(Lot lot) {

        if (lot == null) {
            throw new IllegalArgumentException(
                    "Le lot est obligatoire."
            );
        }

        // Vérifier si le lot existe déjà
        if (rechercherLot(lot.getIdLot()) != null) {
            throw new IllegalArgumentException(
                    "Ce lot existe deja."
            );
        }

        // Vérifier la conformité sanitaire
        if (!lot.verifierConformiteSanitaire()) {
            throw new IllegalArgumentException(
                    "Le lot n'est pas conforme sanitairement."
            );
        }

        lots.add(lot);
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

    // Récupérer les lots d'un restaurant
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

            // Vérifier la catégorie
            boolean eligible =
                    beneficiaire.estEligiblePourLot(
                            lot.getCategorie()
                    );

            // Vérifier la conformité sanitaire
            boolean conforme =
                    lot.verifierConformiteSanitaire();

            // Vérifier la zone géographique
            boolean memeZone =
                    lot.estDansZone(beneficiaire);

            // Vérifier toutes les conditions
            if (disponible && eligible && conforme
                    && memeZone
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
            throw new IllegalArgumentException(
                    "Le beneficiaire est obligatoire."
            );
        }

        // Rechercher le lot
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

        // Vérifier l'éligibilité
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

        // Vérifier la zone géographique
        if (!lot.estDansZone(beneficiaire)) {
            throw new IllegalArgumentException(
                    "Le lot n'est pas dans votre zone."
            );
        }

        // Vérifier les conditions d'éligibilité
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
        // Cette méthode appelle déjà lot.reserver()
        reservation.validerReservation();

        // Ajouter la réservation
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

    // Calculer l'impact écologique global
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

    // Calculer le poids total valorisé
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

    // Afficher le bilan écologique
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
