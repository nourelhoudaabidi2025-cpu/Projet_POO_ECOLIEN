package ecoliens.model;

import ecoliens.interfaces.Collectable;
import ecoliens.interfaces.Impactable;

/**
 * Un lot (invendu alimentaire ou biodéchet) publié par un restaurant.
 * Implémente deux interfaces : Collectable et Impactable.
 */
public class Lot implements Collectable, Impactable {

    private static final double FACTEUR_CO2 = 2.5; // kg de CO2 évités par kg de lot

    private int idLot;
    private String description;
    private double poidsKg;
    private CategorieLot categorie;
    private StatutLot statut;
    private boolean conforme;

    public Lot(int idLot, String description, double poidsKg,
               CategorieLot categorie, boolean conforme) {
        this.idLot = idLot;
        this.description = description;
        setPoidsKg(poidsKg);              // RG-04 : vérification du poids
        this.categorie = categorie;
        this.conforme = conforme;
        this.statut = StatutLot.DISPONIBLE; // statut initial
    }

    public boolean validerTriSanitaire() {
        return conforme;
    }
    @Override
    public boolean estEligible(Acteur a) {
        if (a instanceof Beneficiaire) {
            Beneficiaire b = (Beneficiaire) a;
            return b.estEligiblePourLot(categorie);
        }
        return false; // un restaurant n'est pas bénéficiaire
    }

    @Override
    public boolean verifierConformiteSanitaire() {
        return conforme;
    }

    @Override
    public double calculerImpactCO2() {
        return poidsKg * FACTEUR_CO2;
    }

    /** RG-05 : seul le poids des lots réservés ou collectés est "valorisé". */
    @Override
    public double getPoidsValorise() {
        if (statut == StatutLot.RESERVE || statut == StatutLot.COLLECTE) {
            return poidsKg;
        }
        return 0;
    }

    
    public void reserver() {
        if (statut != StatutLot.DISPONIBLE) {
            throw new IllegalStateException("Lot " + idLot + " deja reserve ou collecte.");
        }
        statut = StatutLot.RESERVE;
    }

    //  Getters/setters 

    public int getIdLot() { return idLot; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPoidsKg() { return poidsKg; }
    public void setPoidsKg(double poidsKg) {
        if (poidsKg <= 0) {
            throw new IllegalArgumentException("Le poids doit etre superieur a 0 (RG-04).");
        }
        this.poidsKg = poidsKg;
    }

    public CategorieLot getCategorie() { return categorie; }

    public StatutLot getStatut() { return statut; }
    public void setStatut(StatutLot statut) { this.statut = statut; }

    public boolean isConforme() { return conforme; }
    public void setConforme(boolean conforme) { this.conforme = conforme; }

    @Override
    public String toString() {
        return "Lot #" + idLot + " - " + description + " (" + poidsKg + " kg, "
                + categorie + ", " + statut + ")";
    }
}
