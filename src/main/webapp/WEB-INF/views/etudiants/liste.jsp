<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Étudiants" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="page-header">
    <div>
        <h1>Liste des étudiants</h1>
        <p class="subtitle"><c:out value="${totalEtudiants}"/> étudiant(s) trouvé(s)</p>
    </div>
    <c:if test="${sessionScope.utilisateur.admin}">
        <a class="btn btn-primary" href="<c:url value='/etudiants?action=nouveau'/>">+ Nouvel étudiant</a>
    </c:if>
</div>

<div class="card">
    <form method="get" action="<c:url value='/etudiants'/>" class="filter-bar">
        <div class="form-group">
            <label for="q">Recherche (nom, prénom ou matricule)</label>
            <input type="text" id="q" name="q" placeholder="Ex. Traoré ou ETU00001"
                   value="<c:out value='${q}'/>">
        </div>

        <div class="form-group" style="max-width: 280px;">
            <label for="filiere">Filière</label>
            <select id="filiere" name="filiere">
                <option value="">Toutes les filières</option>
                <c:forEach items="${filieres}" var="f">
                    <option value="${f.id}" <c:if test="${filiereSelectionnee == f.id}">selected</c:if>>
                        <c:out value="${f.code} – ${f.libelle}"/>
                    </option>
                </c:forEach>
            </select>
        </div>

        <div style="display: flex; gap: 0.5rem;">
            <button type="submit" class="btn btn-primary">Filtrer</button>
            <a class="btn btn-secondary" href="<c:url value='/etudiants'/>">Réinitialiser</a>
        </div>
    </form>
</div>

<div class="card">
    <c:choose>
        <c:when test="${empty etudiants}">
            <div class="empty-state">Aucun étudiant ne correspond aux critères sélectionnés.</div>
        </c:when>
        <c:otherwise>
            <div class="table-wrapper">
                <table>
                    <thead>
                        <tr>
                            <th>Matricule</th>
                            <th>Nom &amp; Prénom</th>
                            <th>E-mail</th>
                            <th>Date de naissance</th>
                            <th>Filière</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${etudiants}" var="e">
                            <tr>
                                <td><span class="badge badge-code"><c:out value="${e.matricule}"/></span></td>
                                <td><strong><c:out value="${e.nom}"/></strong> <c:out value="${e.prenom}"/></td>
                                <td><c:out value="${e.email}"/></td>
                                <td><c:out value="${empty e.dateNaissance ? '-' : e.dateNaissance}"/></td>
                                <td><c:out value="${e.filiere.code} – ${e.filiere.libelle}"/></td>
                                <td class="actions-cell">
                                    <a class="btn btn-primary btn-sm"
                                       href="<c:url value='/releve'><c:param name='etudiant' value='${e.id}'/></c:url>">
                                        Relevé
                                    </a>
                                    <c:if test="${sessionScope.utilisateur.admin}">
                                        <a class="btn btn-secondary btn-sm"
                                           href="<c:url value='/etudiants'><c:param name='action' value='modifier'/><c:param name='id' value='${e.id}'/></c:url>">
                                            Modifier
                                        </a>
                                        <form class="inline-form" method="post" action="<c:url value='/etudiants'/>"
                                              onsubmit="return confirm('Supprimer cet étudiant et ses notes associées ?');">
                                            <input type="hidden" name="action" value="supprimer">
                                            <input type="hidden" name="id" value="${e.id}">
                                            <button type="submit" class="btn btn-danger btn-sm">Supprimer</button>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>

            <c:if test="${totalPages > 1}">
                <div class="pagination">
                    <span class="subtitle">Page ${pageCourante} sur ${totalPages}</span>
                    <div class="pagination-links">
                        <c:if test="${pageCourante > 1}">
                            <a href="<c:url value='/etudiants'><c:param name='q' value='${q}'/><c:param name='filiere' value='${filiereSelectionnee}'/><c:param name='page' value='${pageCourante - 1}'/></c:url>">
                                &laquo; Précédent
                            </a>
                        </c:if>

                        <c:forEach begin="1" end="${totalPages}" var="p">
                            <c:choose>
                                <c:when test="${p == pageCourante}">
                                    <span class="active">${p}</span>
                                </c:when>
                                <c:otherwise>
                                    <a href="<c:url value='/etudiants'><c:param name='q' value='${q}'/><c:param name='filiere' value='${filiereSelectionnee}'/><c:param name='page' value='${p}'/></c:url>">
                                        ${p}
                                    </a>
                                </c:otherwise>
                            </c:choose>
                        </c:forEach>

                        <c:if test="${pageCourante < totalPages}">
                            <a href="<c:url value='/etudiants'><c:param name='q' value='${q}'/><c:param name='filiere' value='${filiereSelectionnee}'/><c:param name='page' value='${pageCourante + 1}'/></c:url>">
                                Suivant &raquo;
                            </a>
                        </c:if>
                    </div>
                </div>
            </c:if>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
