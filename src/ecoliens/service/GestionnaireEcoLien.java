package ecoliens.service;

import ecoliens.interfaces.Collectable;
import ecoliens.interfaces.Impactable;
import ecoliens.model.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Point central de l'application : gère les collections List<Acteur>, List<Lot>
 * et List<Reservation> (agrégation) et applique les règles de gestion RG-01 à RG-05.
 */
public class GestionnaireEcoLien {

    private final List<Acteur> acteurs = new ArrayList<>();
    private final List<Lot> lots = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();
    private Acteur acteurConnecte;

    // ---------- Acteurs / authentification (BF-01) ----------

    public void ajouterActeur(Acteur acteur) {
        if (acteur != null) {
            acteurs.add(acteur);
        }
    }

    /** Parcourt tous les acteurs via le type parent (polymorphisme). */
    public boolean sAuthentifier(String email, String mdp) {
        for (Acteur a : acteurs) {
            if (a.sAuthentifier(email, mdp)) {
                acteurConnecte = a;
                return true;
            }
        }
        return false;
    }

    public Acteur getActeurConnecte() { return acteurConnecte; }

    public void deconnecter() { acteurConnecte = null; }

    // ---------- Lots (BF-02, BF-03) ----------

    /**
     * RG-02 : un lot non conforme est rejeté (IllegalArgumentException).
     * Le lot est ajouté avec le statut DISPONIBLE (RG-03).
     */
    public void ajouterLot(Lot lot) {
        if (lot == null) {
            throw new IllegalArgumentException("Lot invalide.");
        }
        if (!lot.verifierConformiteSanitaire()) {
            throw new IllegalArgumentException(
                    "Lot rejete : la checklist de tri sanitaire n'est pas validee (RG-02).");
        }
        if (lot.getStatut() != StatutLot.DISPONIBLE) {
            throw new IllegalArgumentException("Un nouveau lot doit etre DISPONIBLE (RG-03).");
        }
        if (rechercherLot(lot.getIdLot()) != null) {
            throw new IllegalArgumentException("Un lot avec l'identifiant " + lot.getIdLot() + " existe deja.");
        }
        lots.add(lot);
    }

    public int prochainIdLot() {
        int max = 0;
        for (Lot l : lots) {
            max = Math.max(max, l.getIdLot());
        }
        return max + 1;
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
        for (Lot lot : lots) {
            if (lot.getRestaurant() == restaurant) {
                resultat.add(lot);
            }
        }
        return resultat;
    }

    // ---------- Consultation (BF-04) ----------

    /** Lots DISPONIBLES, conformes, de la bonne catégorie (RG-01) et situés dans la zone du bénéficiaire. */
    public List<Lot> filtrerLotsEligibles(Beneficiaire beneficiaire) {
        List<Lot> resultats = new ArrayList<>();
        if (beneficiaire == null) {
            return resultats;
        }
        for (Lot lot : lots) {
            Collectable c = lot; // utilisation du contrat Collectable
            if (lot.getStatut() == StatutLot.DISPONIBLE
                    && c.verifierConformiteSanitaire()
                    && c.estEligible(beneficiaire)
                    && lot.estDansZone(beneficiaire)) {
                resultats.add(lot);
            }
        }
        return resultats;
    }

    // ---------- Réservation (BF-05) ----------

    /**
     * Crée et valide une réservation. Lève une exception explicite si le lot
     * est introuvable, indisponible, non conforme, non éligible ou hors zone.
     */
    public Reservation reserverLot(Beneficiaire beneficiaire, int idLot) {
        if (beneficiaire == null) {
            throw new IllegalArgumentException("Aucun beneficiaire connecte.");
        }
        Lot lot = rechercherLot(idLot);
        if (lot == null) {
            throw new IllegalArgumentException("Lot " + idLot + " introuvable.");
        }
        if (lot.getStatut() != StatutLot.DISPONIBLE) {
            throw new IllegalStateException("Lot " + idLot + " non disponible (deja reserve ou collecte).");
        }
        if (!lot.verifierConformiteSanitaire()) {
            throw new IllegalStateException("Lot " + idLot + " non conforme sur le plan sanitaire.");
        }
        if (!lot.estEligible(beneficiaire)) {
            throw new IllegalStateException("Ce beneficiaire n'est pas eligible pour ce lot (RG-01).");
        }
        if (!lot.estDansZone(beneficiaire)) {
            throw new IllegalStateException("Ce lot n'est pas situe dans votre zone geographique.");
        }

        Reservation reservation = new Reservation(reservations.size() + 1, beneficiaire, lot);
        reservation.validerReservation(); // lot : DISPONIBLE -> RESERVE
        reservations.add(reservation);
        return reservation;
    }

    public List<Reservation> getReservationsDe(Beneficiaire beneficiaire) {
        List<Reservation> resultat = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getBeneficiaire() == beneficiaire) {
                resultat.add(r);
            }
        }
        return resultat;
    }

    // ---------- Impact (BF-06, RG-05) ----------

    /** CO2 évité (kg) des seuls lots réservés ou collectés, via le contrat Impactable. */
    public double calculerImpactGlobal() {
        double total = 0;
        for (Impactable i : lots) {
            if (i.getPoidsValorise() > 0) {
                total += i.calculerImpactCO2();
            }
        }
        return total;
    }

    public double calculerPoidsTotalValorise() {
        double total = 0;
        for (Impactable i : lots) {
            total += i.getPoidsValorise();
        }
        return total;
    }

    public void afficherBilanEcologique() {
        System.out.println("===== BILAN ECOLOGIQUE =====");
        System.out.println("Poids total valorise : " + calculerPoidsTotalValorise() + " kg");
        System.out.println("CO2 evite : " + calculerImpactGlobal() + " kg");
        System.out.println("============================");
    }

    // ---------- Getters ----------

    public List<Acteur> getActeurs() { return acteurs; }
    public List<Lot> getLots() { return lots; }
    public List<Reservation> getReservations() { return reservations; }
}
