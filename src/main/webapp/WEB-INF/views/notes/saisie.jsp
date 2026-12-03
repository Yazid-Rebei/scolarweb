<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Saisie des notes" scope="request"/>
<c:set var="navActive" value="notes" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="card">
    <div class="barre-actions">
        <h1>Saisie des notes</h1>
        <c:if test="${not empty module}">
            <a class="btn btn-secondary btn-sm"
               href="<c:url value='/notes'><c:param name='module' value='${module.id}'/><c:param name='format' value='csv'/></c:url>">
                Exporter CSV
            </a>
        </c:if>
    </div>

    <p><strong>Mes modules :</strong></p>
    <c:choose>
        <c:when test="${empty mesModules}">
            <p>Aucun module ne vous est attribué.</p>
        </c:when>
        <c:otherwise>
            <div class="actions-cell" style="margin-bottom: 1.25rem;">
                <c:forEach items="${mesModules}" var="m">
                    <a class="btn ${not empty module && module.id == m.id ? '' : 'btn-secondary'} btn-sm"
                       href="<c:url value='/notes'><c:param name='module' value='${m.id}'/></c:url>">
                        <c:out value="${m.code} - ${m.intitule} (${m.filiere.code})"/>
                    </a>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>

    <c:if test="${not empty module}">
        <h2>
            Module <c:out value="${module.code} - ${module.intitule}"/>
            (Filière <c:out value="${module.filiere.code}"/>, coef. ${module.coefficient})
        </h2>
        <p class="compteur">Laisser un champ vide signifie « pas encore de note ».</p>

        <c:choose>
            <c:when test="${empty etudiants}">
                <p>Aucun étudiant dans cette filière.</p>
            </c:when>
            <c:otherwise>
                <form method="post" action="<c:url value='/notes'/>">
                    <input type="hidden" name="module" value="${module.id}">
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
                                    <td><c:out value="${e.matricule}"/></td>
                                    <td><c:out value="${e.nom} ${e.prenom}"/></td>
                                    <td>
                                        <input class="input-note"
                                               name="note_${e.id}"
                                               type="number"
                                               min="0"
                                               max="20"
                                               step="0.01"
                                               value="<c:out value='${not empty valeursSaisies ? valeursSaisies[e.id] : notes[e.id].valeur}'/>">
                                        <c:if test="${not empty erreurs[e.id]}">
                                            <span class="erreur"><c:out value="${erreurs[e.id]}"/></span>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>

                    <div class="actions">
                        <button type="submit">Enregistrer les notes</button>
                    </div>
                </form>
            </c:otherwise>
        </c:choose>
    </c:if>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
