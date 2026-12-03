<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titrePage" value="Relevé de notes – ${releve.etudiant.matricule}" scope="request"/>
<c:set var="navActive" value="etudiants" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="page-header">
    <div>
        <h1>Relevé de notes officiel</h1>
        <p class="subtitle">Synthèse des évaluations, moyenne pondérée et décision du jury</p>
    </div>
    <div class="actions-cell no-print">
        <button type="button" class="btn btn-secondary" onclick="window.print();">Imprimer / PDF</button>
        <a class="btn btn-primary"
           href="<c:url value='/releve'><c:param name='etudiant' value='${releve.etudiant.id}'/><c:param name='format' value='csv'/></c:url>">
            Exporter CSV
        </a>
        <a class="btn btn-secondary" href="<c:url value='/etudiants'/>">&larr; Étudiants</a>
    </div>
</div>

<div class="card">
    <div class="transcript-banner">
        <div class="student-identity">
            <span class="avatar-circle avatar-lg">
                <c:out value="${fn:substring(releve.etudiant.prenom, 0, 1)}${fn:substring(releve.etudiant.nom, 0, 1)}"/>
            </span>
            <div>
                <h2 style="margin-bottom: 0.2rem; font-size: 1.25rem;">
                    <c:out value="${releve.etudiant.nom} ${releve.etudiant.prenom}"/>
                </h2>
                <span class="badge badge-code"><c:out value="${releve.etudiant.matricule}"/></span>
            </div>
        </div>
        <div>
            <span class="badge badge-code" style="font-size: 0.86rem; padding: 0.35rem 0.8rem;">
                Filière : <c:out value="${releve.etudiant.filiere.code} – ${releve.etudiant.filiere.libelle}"/>
            </span>
        </div>
    </div>

    <div class="meta-grid">
        <div class="meta-item">
            <div class="meta-label">Adresse e-mail</div>
            <div class="meta-value"><c:out value="${releve.etudiant.email}"/></div>
        </div>
        <div class="meta-item">
            <div class="meta-label">Date de naissance</div>
            <div class="meta-value tabular"><c:out value="${empty releve.etudiant.dateNaissance ? '—' : releve.etudiant.dateNaissance}"/></div>
        </div>
        <div class="meta-item">
            <div class="meta-label">Modules de la filière</div>
            <div class="meta-value tabular">${fn:length(releve.notes)} / ${fn:length(releve.modulesFiliere)} évalué(s)</div>
        </div>
    </div>
</div>

<div class="stats-grid">
    <div class="stat-card">
        <div class="stat-label">Moyenne générale pondérée</div>
        <div class="stat-value">
            <c:choose>
                <c:when test="${not empty releve.moyenne}">${releve.moyenne} <span style="font-size: 1rem; color: var(--muted); font-weight: 600;">/ 20</span></c:when>
                <c:otherwise>&mdash;</c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="stat-card accent-teal">
        <div class="stat-label">Décision du jury</div>
        <div class="stat-value" style="margin-top: 0.45rem;">
            <c:choose>
                <c:when test="${releve.decision == 'Admis'}">
                    <span class="badge badge-admis" style="font-size: 1.05rem; padding: 0.36rem 0.95rem;">Admis</span>
                </c:when>
                <c:when test="${releve.decision == 'Rattrapage'}">
                    <span class="badge badge-rattrapage" style="font-size: 1.05rem; padding: 0.36rem 0.95rem;">Rattrapage</span>
                </c:when>
                <c:when test="${releve.decision == 'Ajourné'}">
                    <span class="badge badge-ajourne" style="font-size: 1.05rem; padding: 0.36rem 0.95rem;">Ajourné</span>
                </c:when>
                <c:otherwise>
                    <span class="badge badge-encours" style="font-size: 1.05rem; padding: 0.36rem 0.95rem;">En cours</span>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="stat-card accent-amber">
        <div class="stat-label">Mention</div>
        <div class="stat-value" style="font-size: 1.5rem; margin-top: 0.45rem;">
            <c:out value="${empty releve.mention ? '—' : releve.mention}"/>
        </div>
    </div>
</div>

<div class="card">
    <div class="card-header-bar">
        <h2>Détail des résultats par module</h2>
    </div>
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
                            <th>Appréciation</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${releve.modulesFiliere}" var="m">
                            <c:set var="noteModule" value="${releve.notesParModule[m.id]}"/>
                            <tr>
                                <td><span class="badge badge-code"><c:out value="${m.code}"/></span></td>
                                <td><strong><c:out value="${m.intitule}"/></strong></td>
                                <td class="tabular">${m.coefficient}</td>
                                <td class="tabular">
                                    <c:choose>
                                        <c:when test="${not empty noteModule}">
                                            <strong>${noteModule.valeur}</strong> <span style="color: var(--muted);">/ 20</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span style="color: var(--muted); font-style: italic;">Non noté</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${empty noteModule}">
                                            <span class="badge badge-encours">En attente</span>
                                        </c:when>
                                        <c:when test="${noteModule.valeur < 6}">
                                            <span class="badge badge-ajourne">Note éliminatoire (&lt; 6)</span>
                                        </c:when>
                                        <c:when test="${noteModule.valeur >= 10}">
                                            <span class="badge badge-admis">Validé</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-rattrapage">Compensation / Rattrapage</span>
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

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
