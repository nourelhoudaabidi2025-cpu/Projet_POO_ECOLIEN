package ecoliens.model;

/** Classe abstraite (niveau 1) : acteurs qui collectent des lots. */
public abstract class Beneficiaire extends Acteur {

    public Beneficiaire(int id, String nom, String email, String motDePasse, String zoneGeographique) {
        super(id, nom, email, motDePasse, zoneGeographique);
    }

    /** RG-01 : redéfinie par AssociationAnimale et Agriculteur. */
    public abstract boolean estEligiblePourLot(CategorieLot cat);
}
