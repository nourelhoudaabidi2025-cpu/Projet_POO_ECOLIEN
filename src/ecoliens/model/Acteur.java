package ecoliens.model;
public abstract class Acteur{
  private int id;
  private String nom;
  private String email;
  private String mdp;
  private String zoneGeographique;
  public Acteur(int id, String nom,String email,String mdp,String zoneGeographique){
    this.id=id;
    this.nom=nom;
    this.email=email;
    this.mdp=mdp;
    this.zoneGeographique=zoneGeographique;
  }
  public boolean sAuthentifier(String email,String motdepasse){
    return this.email !=null && this.email.equals(email) &&this.mdp !=null && this.mdp.equals(motdepasse);}

public abstract String getTypeProfil();
public int getId(){
  return id;}
public void setId(int id){
  this.id=id;}

public String getNom(){
  return nom;}

public void setNom(String nom){
   this.nom=nom;}

public String getEmail(){
  return email;}

public void setEmail(String email){
   this.email=email;}

public String getMdp(){
  return mdp;}

public void setMdp(String mdp){
  this.mdp=mdp;}
public String getZoneGeographique(){
  return zoneGeographique;}

public void setZoneGeographique(String zoneGeographique){
this.zoneGeographique=zoneGeographique;}
}
