package ecoliens.model;
public class Agriculteur extends Beneficiaire {
    private String typeCulture;
    private double superficieHectares;
   public Agriculteur(int id, String nom, String email, String motDePasse, String zoneGeographique,String typeCulture, double superficieHectares) {
        super(id, nom, email, motDePasse, zoneGeographique);
        this.typeCulture = typeCulture;
        this.superficieHectares = superficieHectares;}

    @Override
    public boolean estEligiblePourLot(CategorieLot cat) {
        return cat == CategorieLot.BIODECHET_COMPOST;
    }

    @Override
    public String getTypeProfil() {
        return "AGRICULTURE_COMPOST";}
    
    public String getTypeCulture() {
        return typeCulture;}
    

    public void setTypeCulture(String typeCulture) {
        this.typeCulture = typeCulture;}
    public double getSuperficieHectares() {
        return superficieHectares;}
    
    public void setSuperficieHectares(double superficieHectares) {
        this.superficieHectares = superficieHectares;}
    
}
