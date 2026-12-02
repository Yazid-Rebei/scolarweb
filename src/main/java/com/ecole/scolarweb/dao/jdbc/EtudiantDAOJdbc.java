package com.ecole.scolarweb.dao.jdbc;

import com.ecole.scolarweb.dao.EtudiantDAO;
import com.ecole.scolarweb.model.Etudiant;
import java.util.List;
import java.util.Optional;

public class EtudiantDAOJdbc implements EtudiantDAO {
    @Override
    public List<Etudiant> rechercher(String motCle, Integer filiereId, int offset, int limite) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public long compter(String motCle, Integer filiereId) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public List<Etudiant> findByFiliere(int filiereId) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public Optional<Etudiant> findById(int id) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public Etudiant save(Etudiant e) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public boolean delete(int id) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public boolean matriculeExiste(String matricule, int idExclu) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public boolean emailExiste(String email, int idExclu) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }
}
