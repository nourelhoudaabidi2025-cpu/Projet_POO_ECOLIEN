package ecoliens.model;

import ecoliens.interfaces.Collectable;
import ecoliens.interfaces.Impactable;

/**
 * Un lot (invendu alimentaire ou biodéchet) publié par un restaurant.
 * Réalise deux interfaces : Collectable et Impactable.
 */
public class Lot implements Collectable, Impactable {

    private static final double FACTEUR_CO2 = 2.5; // kg de CO2 évités par kg de lot

    private int idLot;
    private String description;
    private double poidsKg;
    private CategorieLot categorie;
    private StatutLot statut;
    private boolean conforme;
    private Restaurant restaurant; // association "publie" (1 restaurant -> 0..* lots)

    public Lot(int idLot, String description, double poidsKg, CategorieLot categorie, boolean conforme) {
        this(idLot, description, poidsKg, categorie, conforme, null);
    }

    public Lot(int idLot, String description, double poidsKg, CategorieLot categorie,
               boolean conforme, Restaurant restaurant) {
        this.idLot = idLot;
        this.description = description;
        this.statut = StatutLot.DISPONIBLE;   // RG-03 : statut initial
        setPoidsKg(poidsKg);                  // RG-04 : poids > 0
        this.categorie = categorie;
        this.conforme = conforme;
        this.restaurant = restaurant;
    }

    /** RG-02 : le lot n'est accepté que si la checklist de tri est validée. */
    public boolean validerTriSanitaire() {
        return conforme;
    }

    /** RG-01 : éligibilité selon la catégorie (polymorphisme via Beneficiaire). */
    @Override
    public boolean estEligible(Acteur a) {
        if (a instanceof Beneficiaire) {
            return ((Beneficiaire) a).estEligiblePourLot(categorie);
        }
        return false; // un restaurant n'est pas bénéficiaire
    }

    /** BF-04 : le lot doit se trouver dans la zone géographique du bénéficiaire. */
    public boolean estDansZone(Beneficiaire b) {
        if (restaurant == null || restaurant.getZoneGeographique() == null) {
            return true; // zone inconnue : pas de restriction
        }
        return restaurant.getZoneGeographique().equalsIgnoreCase(b.getZoneGeographique());
    }

    @Override
    public boolean verifierConformiteSanitaire() {
        return conforme;
    }

    @Override
    public double calculerImpactCO2() {
        return poidsKg * FACTEUR_CO2;
    }

    /** RG-05 : seul le poids des lots réservés ou collectés est « valorisé ». */
    @Override
    public double getPoidsValorise() {
        if (statut == StatutLot.RESERVE || statut == StatutLot.COLLECTE) {
            return poidsKg;
        }
        return 0;
    }

    /** RG-03 : DISPONIBLE -> RESERVE (irréversible). */
    public void reserver() {
        if (statut != StatutLot.DISPONIBLE) {
            throw new IllegalStateException("Lot " + idLot + " deja reserve ou collecte.");
        }
        statut = StatutLot.RESERVE;
    }

    /** Cycle de vie : RESERVE -> COLLECTE. */
    public void collecter() {
        if (statut != StatutLot.RESERVE) {
            throw new IllegalStateException("Seul un lot reserve peut etre marque comme collecte.");
        }
        statut = StatutLot.COLLECTE;
    }

    // Getters / setters

    public int getIdLot() { return idLot; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPoidsKg() { return poidsKg; }

    /** RG-04 : poids strictement positif et non modifiable après réservation. */
    public void setPoidsKg(double poidsKg) {
        if (statut != StatutLot.DISPONIBLE) {
            throw new IllegalStateException("Le poids ne peut plus etre modifie apres reservation (RG-04).");
        }
        if (poidsKg <= 0) {
            throw new IllegalArgumentException("Le poids doit etre superieur a 0 (RG-04).");
        }
        this.poidsKg = poidsKg;
    }

    public CategorieLot getCategorie() { return categorie; }

    public StatutLot getStatut() { return statut; }

    public boolean isConforme() { return conforme; }
    public void setConforme(boolean conforme) { this.conforme = conforme; }

    public Restaurant getRestaurant() { return restaurant; }
    void setRestaurant(Restaurant restaurant) { this.restaurant = restaurant; }

    @Override
    public String toString() {
        String origine = (restaurant != null)
                ? " | " + restaurant.getNom() + " (" + restaurant.getZoneGeographique() + ")" : "";
        return "Lot #" + idLot + " - " + description + " | " + poidsKg + " kg | "
                + categorie + " | " + statut + origine;
    }
}

  
