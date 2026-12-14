package ecoliens.model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Restaurant extends Acteur {

    private String adresse;
    private String matriculeFiscal;
    private final List<Lot> lotsPublies = new ArrayList<>();

    public Restaurant(int id, String nom, String email, String motDePasse,
                      String zoneGeographique, String adresse, String matriculeFiscal) {
        super(id, nom, email, motDePasse, zoneGeographique);
        this.adresse = adresse;
        this.matriculeFiscal = matriculeFiscal;
    }

    public void publierLot(Lot lot) {
        if (lot == null) {
            throw new IllegalArgumentException("Lot invalide.");
        }
        lot.setRestaurant(this);
        if (!lotsPublies.contains(lot)) {
            lotsPublies.add(lot);
        }
    }

    public List<Lot> getLotsPublies() {
        return Collections.unmodifiableList(lotsPublies);
    }

    @Override
    public String getTypeProfil() {
        return "RESTAURANT";
    }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getMatriculeFiscal() { return matriculeFiscal; }
    public void setMatriculeFiscal(String matriculeFiscal) { this.matriculeFiscal = matriculeFiscal; }
}
 
