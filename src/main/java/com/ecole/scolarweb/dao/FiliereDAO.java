package com.ecole.scolarweb.dao;

import com.ecole.scolarweb.model.Filiere;
import java.util.List;
import java.util.Optional;

public interface FiliereDAO {
    List<Filiere> findAll();
    Optional<Filiere> findById(int id);
    Filiere save(Filiere f); // insertion si id == 0, mise à jour sinon
    boolean delete(int id);
    boolean codeExiste(String code, int idExclu);
    List<Object[]> compterEtudiantsParFiliere();
}
