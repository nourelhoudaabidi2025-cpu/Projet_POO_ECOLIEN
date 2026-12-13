package ecoliens.model;
public abstract class Beneficiaire extends Acteur{
  public Beneficiaire(int id, String nom, String email,String motDePasse,String zoneGeographique){
    super(id,nom,email,motDePasse,zoneGeographique);
  }
  public abstract boolean estEligiblePourLot(CategorieLot cat);

}
