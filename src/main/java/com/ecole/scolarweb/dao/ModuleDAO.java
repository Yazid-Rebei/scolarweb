package com.ecole.scolarweb.dao;

import com.ecole.scolarweb.model.Module;
import java.util.List;
import java.util.Optional;

public interface ModuleDAO {
    List<Module> findAll();
    List<Module> findByFiliere(int filiereId);
    List<Module> findByEnseignant(int enseignantId);
    Optional<Module> findById(int id);
    Module save(Module m); // insertion si id == 0, mise à jour sinon
    boolean delete(int id);
    boolean codeExiste(String code, int idExclu);
}
