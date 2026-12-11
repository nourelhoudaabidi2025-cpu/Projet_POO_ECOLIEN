package ecoliens.model;
public abstract class Acteur{
  private int id;
  private string nom;
  private string email;
  private string mdp;
  private string zoneGeographique;
  public Acteur(int id, string nom,string email,string mdp,string zoneGeographique){
    this.id=id;
    this.nom=nom;
    this.email=email;
    this.mdp=mdp;
    this.zoneGeographique=zoneGeographique;
  }
  public boolean Sauthentifier(string email,string motdepasse){
    return this.email !=null && this.email.equals(email) &&this.mdp !=null && this.mdp.equals(mdp);}

public abstract string getTypeProfil();
public int getId(){
  return id;}
public void setId(int id){
  this.id=id;}

public string getNom(){
  return nom;}

public void setNom(string nom){
  return this.nom=nom;}

public string getEmail(){
  return email;}

public void setEmail(string email){
  return this.email=email;}

public string getMdp(){
  return mdp;}

public void setMdp(string mdp){
  this.mdp=mdp;}
public string getZoneGeographique(){
  return zoneGeographique;}

public void setZoneGeographique(string zoneGeograohique){
  this.zoneGeographique=zoneGeographique;}
