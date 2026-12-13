package ecoliens.model;

import java.time.LocalDate;

public class Reservation {

    private int idReservation;
    private LocalDate dateReservation;
    private boolean confirmee;
    private Beneficiaire beneficiaire;
    private Lot lot;

    public Reservation(int idReservation, Beneficiaire beneficiaire, Lot lot) {
        this.idReservation = idReservation;
        this.beneficiaire = beneficiaire;
        this.lot = lot;
        this.dateReservation = LocalDate.now();
        this.confirmee = false;
    }

    public void validerReservation() {
        if (!lot.estEligible(beneficiaire)) {
            throw new IllegalStateException("Ce beneficiaire n'est pas eligible pour ce lot (RG-01).");
        }
        lot.reserver(); 
        confirmee = true;
    }

    /** Bilan écologique : CO2 évité grâce à cette réservation (0 si non confirmée). */
    public double calculerBilan() {
        return confirmee ? lot.calculerImpactCO2() : 0;
    }

    public int getIdReservation() { return idReservation; }
    public LocalDate getDateReservation() { return dateReservation; }
    public boolean isConfirmee() { return confirmee; }
    public Beneficiaire getBeneficiaire() { return beneficiaire; }
    public Lot getLot() { return lot; }

    @Override
    public String toString() {
        return "Reservation #" + idReservation + " (" + dateReservation + ") - " + lot
                + (confirmee ? " [confirmee]" : " [en attente]");
    }
}

