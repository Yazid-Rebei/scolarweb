package com.ecole.scolarweb.service;

import com.ecole.scolarweb.model.Etudiant;
import com.ecole.scolarweb.model.Module;
import com.ecole.scolarweb.model.Note;
import com.ecole.scolarweb.model.Releve;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class ReleveService {

    private static final BigDecimal SEUIL_NOTE_ELIMINATOIRE = BigDecimal.valueOf(6);
    private static final BigDecimal SEUIL_RATTRAPAGE = BigDecimal.valueOf(8);
    private static final BigDecimal SEUIL_ADMISSION = BigDecimal.TEN;
    private static final BigDecimal SEUIL_ASSEZ_BIEN = BigDecimal.valueOf(12);
    private static final BigDecimal SEUIL_BIEN = BigDecimal.valueOf(14);
    private static final BigDecimal SEUIL_TRES_BIEN = BigDecimal.valueOf(16);

    /**
     * @param modulesFiliere tous les modules de la filière de l'étudiant
     * @param notes          les notes de l'étudiant (une par module au plus)
     */
    public Releve calculer(Etudiant etudiant, List<Module> modulesFiliere, List<Note> notes) {
        Releve r = new Releve(etudiant, modulesFiliere, notes);
        if (notes == null || notes.isEmpty()) {
            r.setDecision("En cours");
            return r;
        }

        BigDecimal somme = BigDecimal.ZERO;
        int sommeCoef = 0;
        boolean aNoteEliminatoire = false;

        for (Note n : notes) {
            int coef = n.getModule().getCoefficient();
            somme = somme.add(n.getValeur().multiply(BigDecimal.valueOf(coef)));
            sommeCoef += coef;
            if (n.getValeur().compareTo(SEUIL_NOTE_ELIMINATOIRE) < 0) {
                aNoteEliminatoire = true;
            }
        }

        BigDecimal moyenne = somme.divide(BigDecimal.valueOf(sommeCoef), 2, RoundingMode.HALF_UP);
        r.setMoyenne(moyenne);

        // RG7 : décision calculée seulement quand tous les modules de la filière sont notés
        if (modulesFiliere == null || modulesFiliere.isEmpty()) {
            r.setDecision("En cours");
            return r;
        }
        for (Module m : modulesFiliere) {
            if (!r.getNotesParModule().containsKey(m.getId())) {
                r.setDecision("En cours");
                return r;
            }
        }

        if (moyenne.compareTo(SEUIL_ADMISSION) >= 0 && !aNoteEliminatoire) {
            r.setDecision("Admis");
            // RG8 : Mention (uniquement si Admis)
            if (moyenne.compareTo(SEUIL_TRES_BIEN) >= 0) {
                r.setMention("Très bien");
            } else if (moyenne.compareTo(SEUIL_BIEN) >= 0) {
                r.setMention("Bien");
            } else if (moyenne.compareTo(SEUIL_ASSEZ_BIEN) >= 0) {
                r.setMention("Assez bien");
            } else {
                r.setMention("Passable");
            }
        } else if (moyenne.compareTo(SEUIL_RATTRAPAGE) >= 0) {
            r.setDecision("Rattrapage");
        } else {
            r.setDecision("Ajourné");
        }

        return r;
    }
}
