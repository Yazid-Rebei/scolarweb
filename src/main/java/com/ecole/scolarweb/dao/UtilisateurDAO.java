package com.ecole.scolarweb.dao;

import com.ecole.scolarweb.model.Utilisateur;
import java.util.List;
import java.util.Optional;

public interface UtilisateurDAO {
    Optional<Utilisateur> findByLogin(String login);
    Optional<Utilisateur> findById(int id);
    List<Utilisateur> findByRole(String role);
    List<Utilisateur> findAll();
    Utilisateur save(Utilisateur u); // insertion si id == 0, mise à jour sinon
    boolean delete(int id);
    boolean loginExiste(String login, int idExclu);
    boolean updateMotDePasse(int id, String motDePasseHash);
}
