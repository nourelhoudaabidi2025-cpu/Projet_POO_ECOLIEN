package ecoliens.service;

import ecoliens.interfaces.Impactable;
import ecoliens.model.*;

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

    // Authentification (BF-01)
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

    // RG-02 : un lot non conforme est rejete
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

    public List<Lot> getLotsDuRestaurant(Restaurant restaurant) {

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

    // BF-04 : lots DISPONIBLES, conformes, de la bonne categorie (RG-01) et de la meme zone
    public List<Lot> filtrerLotsEligibles(Beneficiaire beneficiaire) {

        List<Lot> resultats = new ArrayList<>();

        if (beneficiaire == null) {
            return resultats;
        }

        for (Lot lot : lots) {

            boolean disponible = lot.getStatut() == StatutLot.DISPONIBLE;
            boolean conforme = lot.verifierConformiteSanitaire();
            boolean eligible = lot.estEligible(beneficiaire);
            boolean memeZone = lot.estDansZone(beneficiaire);

            if (disponible && conforme && eligible && memeZone) {
                resultats.add(lot);
            }
        }

        return resultats;
    }

    // BF-05 : reservation d'un lot
    // IllegalArgumentException : donnees invalides (beneficiaire null, lot introuvable)
    // IllegalStateException    : reservation impossible (indisponible, non eligible, hors zone...)
    public Reservation reserverLot(Beneficiaire beneficiaire, int idLot) {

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

        // RG-03 : disponibilite
        if (lot.getStatut() != StatutLot.DISPONIBLE) {
            throw new IllegalStateException(
                    "Ce lot n'est pas disponible."
            );
        }

        // RG-01 : categorie autorisee pour ce profil
        if (!beneficiaire.estEligiblePourLot(lot.getCategorie())) {
            throw new IllegalStateException(
                    "Beneficiaire non eligible pour cette categorie."
            );
        }

        // RG-02 : conformite sanitaire
        if (!lot.verifierConformiteSanitaire()) {
            throw new IllegalStateException(
                    "Le lot n'est pas conforme sanitairement."
            );
        }

        // BF-04 : zone geographique
        if (!lot.estDansZone(beneficiaire)) {
            throw new IllegalStateException(
                    "Le lot n'est pas dans votre zone."
            );
        }

        // Creation puis validation de la reservation
        int idReservation = reservations.size() + 1;

        Reservation reservation = new Reservation(
                idReservation,
                beneficiaire,
                lot
        );

        reservation.validerReservation(); // lot : DISPONIBLE -> RESERVE

        reservations.add(reservation);

        return reservation;
    }

    // Reservations d'un beneficiaire
    public List<Reservation> getReservationsDe(Beneficiaire beneficiaire) {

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

    // RG-05 : seuls les lots RESERVE ou COLLECTE comptent
    public double calculerImpactGlobal() {

        double impactTotal = 0;

        for (Lot lot : lots) {

            if (lot.getStatut() == StatutLot.RESERVE
                    || lot.getStatut() == StatutLot.COLLECTE) {

                Impactable impactable = lot;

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

                Impactable impactable = lot;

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

     

       

   
           
