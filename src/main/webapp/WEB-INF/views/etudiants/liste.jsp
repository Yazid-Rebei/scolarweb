<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titrePage" value="Étudiants" scope="request"/>
<c:set var="navActive" value="etudiants" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="page-header">
    <div>
        <h1>Annuaire des étudiants</h1>
        <p class="subtitle"><c:out value="${totalEtudiants}"/> étudiant(s) correspondant à votre sélection</p>
    </div>
    <c:if test="${sessionScope.utilisateur.admin}">
        <a class="btn btn-primary" href="<c:url value='/etudiants?action=nouveau'/>">+ Inscrire un étudiant</a>
    </c:if>
</div>

<div class="card">
    <form method="get" action="<c:url value='/etudiants'/>" class="filter-bar">
        <div class="form-group">
            <label for="q">Rechercher un étudiant</label>
            <input type="text" id="q" name="q" placeholder="Nom, prénom ou matricule (ex. Traoré, ETU00001)"
                   value="<c:out value='${q}'/>">
        </div>

        <div class="form-group" style="max-width: 300px;">
            <label for="filiere">Filtrer par filière</label>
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
            <button type="submit" class="btn btn-primary">Rechercher</button>
            <c:if test="${not empty q || not empty filiereSelectionnee}">
                <a class="btn btn-secondary" href="<c:url value='/etudiants'/>">Réinitialiser</a>
            </c:if>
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
                            <th>Étudiant</th>
                            <th>E-mail</th>
                            <th>Naissance</th>
                            <th>Filière</th>
                            <th>Actions</th>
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
                                        <div>
                                            <strong><c:out value="${e.nom}"/></strong> <c:out value="${e.prenom}"/>
                                        </div>
                                    </div>
                                </td>
                                <td><c:out value="${e.email}"/></td>
                                <td class="tabular"><c:out value="${empty e.dateNaissance ? '—' : e.dateNaissance}"/></td>
                                <td>
                                    <span class="badge badge-code"><c:out value="${e.filiere.code}"/></span>
                                    <span style="color: var(--text-secondary); margin-left: 0.25rem;"><c:out value="${e.filiere.libelle}"/></span>
                                </td>
                                <td class="actions-cell">
                                    <a class="btn btn-primary btn-sm"
                                       href="<c:url value='/releve'><c:param name='etudiant' value='${e.id}'/></c:url>">
                                        Relevé de notes
                                    </a>
                                    <c:if test="${sessionScope.utilisateur.admin}">
                                        <a class="btn btn-secondary btn-sm"
                                           href="<c:url value='/etudiants'><c:param name='action' value='modifier'/><c:param name='id' value='${e.id}'/></c:url>">
                                            Modifier
                                        </a>
                                        <button type="button"
                                                class="btn btn-danger btn-sm"
                                                data-delete-url="<c:url value='/etudiants'/>"
                                                data-delete-id="${e.id}"
                                                data-delete-label="<c:out value='Étudiant ${e.matricule} – ${e.nom} ${e.prenom} (ainsi que ses notes)'/>"
                                                onclick="ouvrirModalSuppression(this)">
                                            Supprimer
                                        </button>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>

            <c:if test="${totalPages > 1}">
                <div class="pagination">
                    <span class="subtitle">Page <strong>${pageCourante}</strong> sur <strong>${totalPages}</strong></span>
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
