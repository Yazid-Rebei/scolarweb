package com.ecole.scolarweb.model;

import jakarta.persistence.*;

@Entity
@Table(name = "utilisateur")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, unique = true, length = 50)
    private String login;

    @Column(name = "mot_de_passe", nullable = false, columnDefinition = "CHAR(64)")
    private String motDePasse;

    @Column(name = "nom_complet", nullable = false, length = 100)
    private String nomComplet;

    @Column(nullable = false, length = 20)
    private String role;

    public Utilisateur() {
    }

    public Utilisateur(int id, String login, String nomComplet, String role) {
        this.id = id;
        this.login = login;
        this.nomComplet = nomComplet;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public void setNomComplet(String nomComplet) {
        this.nomComplet = nomComplet;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public boolean isEnseignant() {
        return "ENSEIGNANT".equals(role);
    }
}
