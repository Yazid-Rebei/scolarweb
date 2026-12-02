package com.ecole.scolarweb.dao;

import com.ecole.scolarweb.model.Etudiant;
import java.util.List;
import java.util.Optional;

public interface EtudiantDAO {
    List<Etudiant> rechercher(String motCle, Integer filiereId, int offset, int limite);
    long compter(String motCle, Integer filiereId);
    List<Etudiant> findByFiliere(int filiereId);
    Optional<Etudiant> findById(int id);
    Etudiant save(Etudiant e); // insertion si id == 0, mise à jour sinon
    boolean delete(int id);
    boolean matriculeExiste(String matricule, int idExclu);
    boolean emailExiste(String email, int idExclu);
}
