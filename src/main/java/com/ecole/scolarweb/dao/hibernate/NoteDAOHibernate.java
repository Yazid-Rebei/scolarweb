package com.ecole.scolarweb.dao.hibernate;

import com.ecole.scolarweb.dao.DAOException;
import com.ecole.scolarweb.dao.NoteDAO;
import com.ecole.scolarweb.model.Etudiant;
import com.ecole.scolarweb.model.Module;
import com.ecole.scolarweb.model.Note;
import com.ecole.scolarweb.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NoteDAOHibernate implements NoteDAO {

    private final SessionFactory sf = HibernateUtil.getSessionFactory();

    @Override
    public List<Note> findByEtudiant(int etudiantId) {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select n from Note n join fetch n.module m "
                          + "where n.etudiant.id = :id order by m.code",
                            Note.class)
                    .setParameter("id", etudiantId)
                    .getResultList();
        }
    }

    @Override
    public List<Note> findByModule(int moduleId) {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select n from Note n join fetch n.etudiant e "
                          + "where n.module.id = :mid order by e.nom, e.prenom",
                            Note.class)
                    .setParameter("mid", moduleId)
                    .getResultList();
        }
    }

    @Override
    public void enregistrerNotesModule(int moduleId, Map<Integer, BigDecimal> notesParEtudiant) {
        if (notesParEtudiant == null || notesParEtudiant.isEmpty()) {
            return;
        }
        try (Session s = sf.openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                // Charger les notes déjà existantes de ce module dans la session courante
                List<Note> listeExistantes = s.createQuery(
                                "select n from Note n where n.module.id = :mid",
                                Note.class)
                        .setParameter("mid", moduleId)
                        .getResultList();

                Map<Integer, Note> existantesParEtudiant = new HashMap<>();
                for (Note n : listeExistantes) {
                    existantesParEtudiant.put(n.getEtudiant().getId(), n);
                }

                Module moduleRef = s.getReference(Module.class, moduleId);

                for (Map.Entry<Integer, BigDecimal> entry : notesParEtudiant.entrySet()) {
                    Integer etudiantId = entry.getKey();
                    BigDecimal valeur = entry.getValue();

                    Note existante = existantesParEtudiant.get(etudiantId);
                    if (existante != null) {
                        // Objet attaché : Hibernate génère automatiquement l'UPDATE au commit
                        existante.setValeur(valeur);
                    } else {
                        Note nouvelle = new Note();
                        nouvelle.setModule(moduleRef);
                        nouvelle.setEtudiant(s.getReference(Etudiant.class, etudiantId));
                        nouvelle.setValeur(valeur);
                        s.persist(nouvelle);
                    }
                }
                tx.commit();
            } catch (RuntimeException ex) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw new DAOException("Erreur lors de l'enregistrement transactionnel des notes", ex);
            }
        }
    }

    @Override
    public long compterParModule(int moduleId) {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select count(n) from Note n where n.module.id = :mid",
                            Long.class)
                    .setParameter("mid", moduleId)
                    .getSingleResult();
        }
    }

    @Override
    public List<Object[]> calculerTauxReussiteParModule() {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select m.code, m.intitule, count(n), "
                          + "case when count(n) = 0 then 0.0 "
                          + "else 100.0 * sum(case when n.valeur >= 10 then 1 else 0 end) / count(n) end "
                          + "from Module m left join Note n on n.module = m "
                          + "group by m.id, m.code, m.intitule order by m.code",
                            Object[].class)
                    .getResultList();
        }
    }

    @Override
    public List<Object[]> findMeilleuresMoyennes(int limite) {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select e.id, e.matricule, e.nom, e.prenom, f.code, "
                          + "round(sum(n.valeur * m.coefficient) / sum(m.coefficient), 2) "
                          + "from Note n join n.etudiant e join e.filiere f join n.module m "
                          + "group by e.id, e.matricule, e.nom, e.prenom, f.code "
                          + "order by sum(n.valeur * m.coefficient) / sum(m.coefficient) desc, e.nom asc",
                            Object[].class)
                    .setMaxResults(limite)
                    .getResultList();
        }
    }
}
