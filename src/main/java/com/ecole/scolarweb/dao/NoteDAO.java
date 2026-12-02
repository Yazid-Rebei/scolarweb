package com.ecole.scolarweb.dao;

import com.ecole.scolarweb.model.Note;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public interface NoteDAO {
    List<Note> findByEtudiant(int etudiantId);
    List<Note> findByModule(int moduleId);
    void enregistrerNotesModule(int moduleId, Map<Integer, BigDecimal> notesParEtudiant);
    long compterParModule(int moduleId);
    List<Object[]> calculerTauxReussiteParModule();
    List<Object[]> findMeilleuresMoyennes(int limite);

    default Map<Integer, Note> mapParEtudiantPourModule(int moduleId) {
        Map<Integer, Note> map = new LinkedHashMap<>();
        for (Note n : findByModule(moduleId)) {
            if (n.getEtudiant() != null) {
                map.put(n.getEtudiant().getId(), n);
            }
        }
        return map;
    }
}
