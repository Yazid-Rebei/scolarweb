package com.ecole.scolarweb.dao.jdbc;

import com.ecole.scolarweb.dao.NoteDAO;
import com.ecole.scolarweb.model.Note;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class NoteDAOJdbc implements NoteDAO {
    @Override
    public List<Note> findByEtudiant(int etudiantId) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public List<Note> findByModule(int moduleId) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public void enregistrerNotesModule(int moduleId, Map<Integer, BigDecimal> notesParEtudiant) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public long compterParModule(int moduleId) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public List<Object[]> calculerTauxReussiteParModule() {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public List<Object[]> findMeilleuresMoyennes(int limite) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }
}
