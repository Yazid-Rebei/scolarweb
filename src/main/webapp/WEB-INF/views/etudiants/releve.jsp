<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Relevé de notes – ${releve.etudiant.matricule}" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="page-header">
    <div>
        <h1>Relevé de notes officiel</h1>
        <p class="subtitle">Année universitaire &middot; Filière <c:out value="${releve.etudiant.filiere.code} – ${releve.etudiant.filiere.libelle}"/></p>
    </div>
    <div class="actions-cell">
        <a class="btn btn-primary"
           href="<c:url value='/releve'><c:param name='etudiant' value='${releve.etudiant.id}'/><c:param name='format' value='csv'/></c:url>">
            Exporter en CSV
        </a>
        <a class="btn btn-secondary" href="<c:url value='/etudiants'/>">Retour aux étudiants</a>
    </div>
</div>

<div class="card">
    <div class="form-grid">
        <div>
            <p><strong>Matricule :</strong> <span class="badge badge-code"><c:out value="${releve.etudiant.matricule}"/></span></p>
            <p><strong>Étudiant :</strong> <c:out value="${releve.etudiant.nom} ${releve.etudiant.prenom}"/></p>
            <p><strong>E-mail :</strong> <c:out value="${releve.etudiant.email}"/></p>
        </div>
        <div>
            <p><strong>Date de naissance :</strong> <c:out value="${empty releve.etudiant.dateNaissance ? '-' : releve.etudiant.dateNaissance}"/></p>
            <p><strong>Filière :</strong> <c:out value="${releve.etudiant.filiere.code} – ${releve.etudiant.filiere.libelle}"/></p>
        </div>
    </div>
</div>

<div class="card">
    <h2>Détail des notes par module</h2>
    <c:choose>
        <c:when test="${empty releve.modulesFiliere}">
            <div class="empty-state">Aucun module n'est rattaché à cette filière.</div>
        </c:when>
        <c:otherwise>
            <div class="table-wrapper">
                <table>
                    <thead>
                        <tr>
                            <th>Code</th>
                            <th>Intitulé du module</th>
                            <th>Coefficient</th>
                            <th>Note / 20</th>
                            <th>Observation</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${releve.modulesFiliere}" var="m">
                            <c:set var="noteModule" value="${releve.notesParModule[m.id]}"/>
                            <tr>
                                <td><span class="badge badge-code"><c:out value="${m.code}"/></span></td>
                                <td><c:out value="${m.intitule}"/></td>
                                <td>${m.coefficient}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty noteModule}">
                                            <strong>${noteModule.valeur}</strong> / 20
                                        </c:when>
                                        <c:otherwise>
                                            <span style="color: var(--muted); font-style: italic;">Non noté</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${empty noteModule}">En attente de saisie</c:when>
                                        <c:when test="${noteModule.valeur < 6}">
                                            <span class="badge badge-ajourne">Note éliminatoire (&lt; 6)</span>
                                        </c:when>
                                        <c:when test="${noteModule.valeur >= 10}">
                                            <span class="badge badge-admis">Module validé</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-rattrapage">Non validé</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<div class="stats-grid">
    <div class="stat-card">
        <div class="stat-label">Moyenne générale pondérée</div>
        <div class="stat-value">
            <c:choose>
                <c:when test="${not empty releve.moyenne}">${releve.moyenne} / 20</c:when>
                <c:otherwise>&mdash;</c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="stat-card">
        <div class="stat-label">Décision du jury</div>
        <div class="stat-value" style="margin-top: 0.25rem;">
            <c:choose>
                <c:when test="${releve.decision == 'Admis'}">
                    <span class="badge badge-admis" style="font-size: 1.1rem; padding: 0.35rem 0.9rem;">Admis</span>
                </c:when>
                <c:when test="${releve.decision == 'Rattrapage'}">
                    <span class="badge badge-rattrapage" style="font-size: 1.1rem; padding: 0.35rem 0.9rem;">Rattrapage</span>
                </c:when>
                <c:when test="${releve.decision == 'Ajourné'}">
                    <span class="badge badge-ajourne" style="font-size: 1.1rem; padding: 0.35rem 0.9rem;">Ajourné</span>
                </c:when>
                <c:otherwise>
                    <span class="badge badge-encours" style="font-size: 1.1rem; padding: 0.35rem 0.9rem;">En cours</span>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="stat-card">
        <div class="stat-label">Mention</div>
        <div class="stat-value">
            <c:out value="${empty releve.mention ? '—' : releve.mention}"/>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
