package com.ecole.scolarweb.dao.hibernate;

import com.ecole.scolarweb.dao.DAOException;
import com.ecole.scolarweb.dao.ModuleDAO;
import com.ecole.scolarweb.model.Filiere;
import com.ecole.scolarweb.model.Module;
import com.ecole.scolarweb.model.Utilisateur;
import com.ecole.scolarweb.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class ModuleDAOHibernate implements ModuleDAO {

    private final SessionFactory sf = HibernateUtil.getSessionFactory();

    @Override
    public List<Module> findAll() {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select m from Module m join fetch m.filiere left join fetch m.enseignant "
                          + "order by m.filiere.code, m.code",
                            Module.class)
                    .getResultList();
        }
    }

    @Override
    public List<Module> findByFiliere(int filiereId) {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select m from Module m join fetch m.filiere left join fetch m.enseignant "
                          + "where m.filiere.id = :fid order by m.code",
                            Module.class)
                    .setParameter("fid", filiereId)
                    .getResultList();
        }
    }

    @Override
    public List<Module> findByEnseignant(int enseignantId) {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select m from Module m join fetch m.filiere left join fetch m.enseignant "
                          + "where m.enseignant.id = :ens order by m.code",
                            Module.class)
                    .setParameter("ens", enseignantId)
                    .getResultList();
        }
    }

    @Override
    public Optional<Module> findById(int id) {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select m from Module m join fetch m.filiere left join fetch m.enseignant "
                          + "where m.id = :id",
                            Module.class)
                    .setParameter("id", id)
                    .uniqueResultOptional();
        }
    }

    @Override
    public Module save(Module m) {
        try (Session s = sf.openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                if (m.getFiliere() != null && m.getFiliere().getId() > 0) {
                    m.setFiliere(s.getReference(Filiere.class, m.getFiliere().getId()));
                }
                if (m.getEnseignant() != null && m.getEnseignant().getId() > 0) {
                    m.setEnseignant(s.getReference(Utilisateur.class, m.getEnseignant().getId()));
                } else {
                    m.setEnseignant(null);
                }

                Module resultat;
                if (m.getId() == 0) {
                    s.persist(m);
                    resultat = m;
                } else {
                    resultat = s.merge(m);
                }
                tx.commit();
                return resultat;
            } catch (RuntimeException ex) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw new DAOException("Erreur lors de l'enregistrement du module", ex);
            }
        }
    }

    @Override
    public boolean delete(int id) {
        try (Session s = sf.openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                Module m = s.get(Module.class, id);
                if (m == null) {
                    tx.commit();
                    return false;
                }
                s.remove(m);
                tx.commit();
                return true;
            } catch (RuntimeException ex) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw new DAOException("Erreur lors de la suppression du module", ex);
            }
        }
    }

    @Override
    public boolean codeExiste(String code, int idExclu) {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select count(m) from Module m where lower(m.code) = lower(:c) and m.id <> :id",
                            Long.class)
                    .setParameter("c", code)
                    .setParameter("id", idExclu)
                    .getSingleResult() > 0;
        }
    }
}
