<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titrePage" value="Saisie des notes" scope="request"/>
<c:set var="navActive" value="notes" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="page-header">
    <div>
        <h1>Saisie des notes par module</h1>
        <p class="subtitle">Sélectionnez un module dont vous êtes responsable et enregistrez les notes en un clic</p>
    </div>
    <c:if test="${not empty module}">
        <a class="btn btn-secondary"
           href="<c:url value='/notes'><c:param name='module' value='${module.id}'/><c:param name='format' value='csv'/></c:url>">
            Exporter ce module en CSV
        </a>
    </c:if>
</div>

<div class="card">
    <h2>Mes modules attribués</h2>
    <c:choose>
        <c:when test="${empty mesModules}">
            <div class="empty-state">Aucun module ne vous est actuellement attribué.</div>
        </c:when>
        <c:otherwise>
            <div class="module-pills">
                <c:forEach items="${mesModules}" var="m">
                    <a class="btn ${not empty module && module.id == m.id ? 'btn-primary' : 'btn-secondary'}"
                       href="<c:url value='/notes'><c:param name='module' value='${m.id}'/></c:url>">
                        <c:out value="${m.code} – ${m.intitule} (${m.filiere.code}, coef. ${m.coefficient})"/>
                    </a>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<c:if test="${not empty module}">
    <div class="card">
        <div class="card-header-bar">
            <div>
                <h2>
                    <span class="badge badge-code"><c:out value="${module.code}"/></span>
                    <c:out value="${module.intitule}"/>
                </h2>
                <p class="subtitle">
                    Filière <c:out value="${module.filiere.code} – ${module.filiere.libelle}"/>
                    &middot; Coefficient <strong>${module.coefficient}</strong>
                    &middot; ${fn:length(etudiants)} étudiant(s)
                </p>
            </div>
            <span class="badge badge-encours">Champ vide = aucune modification</span>
        </div>

        <c:choose>
            <c:when test="${empty etudiants}">
                <div class="empty-state">Aucun étudiant n'est inscrit dans cette filière.</div>
            </c:when>
            <c:otherwise>
                <form method="post" action="<c:url value='/notes'/>">
                    <input type="hidden" name="module" value="${module.id}">
                    <div class="table-wrapper">
                        <table>
                            <thead>
                                <tr>
                                    <th style="width: 150px;">Matricule</th>
                                    <th>Étudiant</th>
                                    <th style="width: 220px;">Statut actuel</th>
                                    <th style="width: 240px;">Note / 20</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach items="${etudiants}" var="e">
                                    <tr>
                                        <td class="tabular"><span class="badge badge-code"><c:out value="${e.matricule}"/></span></td>
                                        <td>
                                            <div class="student-identity">
                                                <span class="avatar-circle">
                                                    <c:out value="${fn:substring(e.prenom, 0, 1)}${fn:substring(e.nom, 0, 1)}"/>
                                                </span>
                                                <div><strong><c:out value="${e.nom}"/></strong> <c:out value="${e.prenom}"/></div>
                                            </div>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty notes[e.id]}">
                                                    <span class="badge badge-admis">Noté (${notes[e.id].valeur}/20)</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge badge-encours">Non noté</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <input class="input-note ${not empty erreurs[e.id] ? 'input-invalid' : ''}"
                                                   name="note_${e.id}"
                                                   type="number"
                                                   min="0"
                                                   max="20"
                                                   step="0.01"
                                                   placeholder="—"
                                                   value="<c:out value='${not empty valeursSaisies ? valeursSaisies[e.id] : notes[e.id].valeur}'/>">
                                            <c:if test="${not empty erreurs[e.id]}">
                                                <span class="erreur"><c:out value="${erreurs[e.id]}"/></span>
                                            </c:if>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>

                    <div class="form-actions" style="justify-content: flex-end;">
                        <button type="submit" class="btn btn-primary" style="padding: 0.65rem 1.4rem;">
                            Enregistrer toutes les notes
                        </button>
                    </div>
                </form>
            </c:otherwise>
        </c:choose>
    </div>
</c:if>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
