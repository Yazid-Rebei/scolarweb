<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Saisie des notes" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="page-header">
    <div>
        <h1>Saisie des notes par module</h1>
        <p class="subtitle">Sélectionnez un de vos modules responsables puis saisissez les notes sur 20</p>
    </div>
    <c:if test="${not empty module}">
        <a class="btn btn-secondary"
           href="<c:url value='/notes'><c:param name='module' value='${module.id}'/><c:param name='format' value='csv'/></c:url>">
            Exporter ce module en CSV
        </a>
    </c:if>
</div>

<div class="card">
    <h2>Mes modules responsables</h2>
    <c:choose>
        <c:when test="${empty mesModules}">
            <div class="empty-state">Aucun module ne vous est actuellement attribué.</div>
        </c:when>
        <c:otherwise>
            <div class="actions-cell">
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
        <h2>
            Module <c:out value="${module.code} – ${module.intitule}"/>
            &middot; Filière <c:out value="${module.filiere.code}"/> (Coef. ${module.coefficient})
        </h2>
        <p class="subtitle" style="margin-bottom: 1rem;">
            Un champ laissé vide signifie « pas encore de note » : il ne crée rien et n'efface aucune note existante.
        </p>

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
                                    <th>Matricule</th>
                                    <th>Nom &amp; Prénom</th>
                                    <th>Note / 20</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach items="${etudiants}" var="e">
                                    <tr>
                                        <td><span class="badge badge-code"><c:out value="${e.matricule}"/></span></td>
                                        <td><c:out value="${e.nom} ${e.prenom}"/></td>
                                        <td>
                                            <input class="input-note"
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

                    <div class="form-actions">
                        <button type="submit" class="btn btn-primary">Enregistrer les notes</button>
                    </div>
                </form>
            </c:otherwise>
        </c:choose>
    </div>
</c:if>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
