package tommy_parfait.projet.cpoo.elements;

import tommy_parfait.projet.cpoo.model.Team;

public interface Vulnerable extends Element {

    double getEnergie();
    double recevoirDegats(double montant, Team nouvelAssaillant);
    double recevoirSoin(double montant);
    Team getEquipe();
}
