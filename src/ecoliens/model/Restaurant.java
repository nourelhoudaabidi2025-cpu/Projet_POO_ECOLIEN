package ecoliens.model;
public class Restaurant extends Acteur{
  private String adresse;
  private String matriculeFiscal;
  public Restaurant(int id,String nom,String email,String mdp, String zoneGeographique,String adresse, String matriculeFiscal){
      super(id,nom,email,mdp,zoneGeographique);
    this.adresse=adresse;
    this.matriculeFiscal=matriculeFiscal;
  }
  public void publierLot(Lot lot){
    System.out.println("Lot publie par le restau"+getNom()+":"+lot.getDescription());}

  @Override
  public String getTypeProfil(){
    return "RESTAURANT";}
  public String getAdresse(){
    return adresse;}
  public void setAdresse(String adresse){
    this.adresse=adresse;}
  public String getMatriculeFiscal(){
    return matriculeFiscal;}

  public void setMatriculeFiscal(String matriculeFiscal){
    this.matriculeFiscal=matriculeFiscal;}
}
  
