package ecoliens.model;
public class AssociationAnimale extends Beneficiaire{
  private String numeroAgrement;
  private int capaciteAnimaux;
 public AssociationAnimale(int id, String nom,String email,String motDePasse,String zoneGeographique,String numeroAgrement,int capaciteAnimaux){
   super(id,nom,email,motDePasse,zoneGeographique);
   this.numeroAgrement=numeroAgrement;
   this.capaciteAnimaux=capaciteAnimaux;}

  @Override 
  public boolean estEligiblePourLot(CategorieLot cat){
    return cat == CategorieLot.INVENDU_ALIMENTAIRE;}
  @Override 
  public String getTypeProfil(){
    return "ASSOCIATION_ANIMALE";}
  public String getNumeroAgrement(){
    return numeroAgrement;}
  public void setNumeroAgrement(String numeroAgrement){
    this.numeroAgrement=numeroAgrement;}
  public int getCapaciteAnimaux(){
    return capaciteAnimaux;}
  public void setCapaciteAnimaux(int capaciteAnimaux){
    this.capaciteAnimaux=capaciteAnimaux;}
}
  
