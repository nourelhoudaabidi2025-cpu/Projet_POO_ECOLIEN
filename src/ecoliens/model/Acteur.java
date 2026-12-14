package ecoliens.model;

public abstract class Acteur {
    private int id;
    private String nom;
    private String email;
    private String motDePasse;
    private String zoneGeographique;

    public Acteur(int id, String nom, String email, String mdp, String zoneGeographique) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.motDePasse = mdp;
        this.zoneGeographique = zoneGeographique;
    }

    public boolean sAuthentifier(String email, String mdp) {
        return this.email != null && this.email.equalsIgnoreCase(email)
                && this.motDePasse != null && this.motDePasse.equals(mdp);
    }

    public abstract String getTypeProfil();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public String getZoneGeographique() { return zoneGeographique; }
    public void setZoneGeographique(String zoneGeographique) { this.zoneGeographique = zoneGeographique; }
}
