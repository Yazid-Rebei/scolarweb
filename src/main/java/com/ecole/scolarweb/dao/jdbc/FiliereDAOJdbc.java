package com.ecole.scolarweb.dao.jdbc;

import com.ecole.scolarweb.dao.FiliereDAO;
import com.ecole.scolarweb.model.Filiere;
import java.util.List;
import java.util.Optional;

public class FiliereDAOJdbc implements FiliereDAO {
    @Override
    public List<Filiere> findAll() {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public Optional<Filiere> findById(int id) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public Filiere save(Filiere f) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public boolean delete(int id) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public boolean codeExiste(String code, int idExclu) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public List<Object[]> compterEtudiantsParFiliere() {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }
}
