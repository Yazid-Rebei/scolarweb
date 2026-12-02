package com.ecole.scolarweb.model;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Releve {

    private Etudiant etudiant;
    private List<Module> modulesFiliere;
    private List<Note> notes;
    private Map<Integer, Note> notesParModule;
    private BigDecimal moyenne;
    private String decision;
    private String mention;

    public Releve() {
    }

    public Releve(Etudiant etudiant, List<Note> notes) {
        this(etudiant, Collections.emptyList(), notes);
    }

    public Releve(Etudiant etudiant, List<Module> modulesFiliere, List<Note> notes) {
        this.etudiant = etudiant;
        this.modulesFiliere = modulesFiliere != null ? modulesFiliere : Collections.emptyList();
        this.notes = notes != null ? notes : Collections.emptyList();
        this.notesParModule = new LinkedHashMap<>();
        for (Note n : this.notes) {
            if (n.getModule() != null) {
                this.notesParModule.put(n.getModule().getId(), n);
            }
        }
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant etudiant) {
        this.etudiant = etudiant;
    }

    public List<Module> getModulesFiliere() {
        return modulesFiliere;
    }

    public void setModulesFiliere(List<Module> modulesFiliere) {
        this.modulesFiliere = modulesFiliere;
    }

    public List<Note> getNotes() {
        return notes;
    }

    public void setNotes(List<Note> notes) {
        this.notes = notes;
    }

    public Map<Integer, Note> getNotesParModule() {
        return notesParModule;
    }

    public void setNotesParModule(Map<Integer, Note> notesParModule) {
        this.notesParModule = notesParModule;
    }

    public BigDecimal getMoyenne() {
        return moyenne;
    }

    public void setMoyenne(BigDecimal moyenne) {
        this.moyenne = moyenne;
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public String getMention() {
        return mention;
    }

    public void setMention(String mention) {
        this.mention = mention;
    }
}
