package com.ecole.scolarweb.dao.jdbc;

import com.ecole.scolarweb.dao.ModuleDAO;
import com.ecole.scolarweb.model.Module;
import java.util.List;
import java.util.Optional;

public class ModuleDAOJdbc implements ModuleDAO {
    @Override
    public List<Module> findAll() {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public List<Module> findByFiliere(int filiereId) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public List<Module> findByEnseignant(int enseignantId) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public Optional<Module> findById(int id) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public Module save(Module m) {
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
}
