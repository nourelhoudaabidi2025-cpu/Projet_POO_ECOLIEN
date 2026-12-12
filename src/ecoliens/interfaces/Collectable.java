
package ecoliens.interfaces;

import ecoliens.model.Acteur;

public interface Collectable {

    boolean estEligible(Acteur acteur);

    boolean verifierConformiteSanitaire();
}

