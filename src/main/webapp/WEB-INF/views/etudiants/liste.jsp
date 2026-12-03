<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Étudiants" scope="request"/>
<c:set var="navActive" value="etudiants" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="card">
    <div class="barre-actions">
        <h1>Étudiants</h1>
        <c:if test="${sessionScope.utilisateur.admin}">
            <a class="btn" href="<c:url value='/etudiants?action=nouveau'/>">+ Ajouter un étudiant</a>
        </c:if>
    </div>

    <form method="get" action="<c:url value='/etudiants'/>" class="recherche">
        <input type="text" name="q" placeholder="Nom, prénom ou matricule..." value="<c:out value='${q}'/>">
        <select name="filiere">
            <option value="">Toutes les filières</option>
            <c:forEach items="${filieres}" var="f">
                <option value="${f.id}" <c:if test="${filiereSelectionnee == f.id}">selected</c:if>>
                    <c:out value="${f.code} - ${f.libelle}"/>
                </option>
            </c:forEach>
        </select>
        <button type="submit">Filtrer</button>
        <c:if test="${not empty q || not empty filiereSelectionnee}">
            <a class="btn btn-secondary" href="<c:url value='/etudiants'/>">Réinitialiser</a>
        </c:if>
    </form>

    <p class="compteur"><c:out value="${totalEtudiants}"/> étudiant(s) trouvé(s)</p>

    <c:choose>
        <c:when test="${empty etudiants}">
            <p>Aucun étudiant trouvé.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                    <tr>
                        <th>Matricule</th>
                        <th>Nom</th>
                        <th>Prénom</th>
                        <th>E-mail</th>
                        <th>Naissance</th>
                        <th>Filière</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${etudiants}" var="e">
                        <tr>
                            <td><c:out value="${e.matricule}"/></td>
                            <td><c:out value="${e.nom}"/></td>
                            <td><c:out value="${e.prenom}"/></td>
                            <td><c:out value="${e.email}"/></td>
                            <td><c:out value="${empty e.dateNaissance ? '-' : e.dateNaissance}"/></td>
                            <td><c:out value="${e.filiere.code}"/></td>
                            <td class="actions-cell">
                                <a class="btn btn-sm" href="<c:url value='/releve'><c:param name='etudiant' value='${e.id}'/></c:url>">Relevé</a>
                                <c:if test="${sessionScope.utilisateur.admin}">
                                    <a class="btn btn-secondary btn-sm"
                                       href="<c:url value='/etudiants'><c:param name='action' value='modifier'/><c:param name='id' value='${e.id}'/></c:url>">Modifier</a>
                                    <button type="button"
                                            class="danger btn-sm"
                                            data-delete-url="<c:url value='/etudiants'/>"
                                            data-delete-id="${e.id}"
                                            data-delete-label="<c:out value='${e.matricule} - ${e.nom} ${e.prenom}'/>"
                                            onclick="ouvrirModalSuppression(this)">Supprimer</button>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>

            <c:if test="${totalPages > 1}">
                <div class="pagination">
                    <c:if test="${pageCourante > 1}">
                        <a href="<c:url value='/etudiants'><c:param name='q' value='${q}'/><c:param name='filiere' value='${filiereSelectionnee}'/><c:param name='page' value='${pageCourante - 1}'/></c:url>">&laquo; Précédent</a>
                    </c:if>
                    <c:forEach begin="1" end="${totalPages}" var="p">
                        <c:choose>
                            <c:when test="${p == pageCourante}">
                                <strong>${p}</strong>
                            </c:when>
                            <c:otherwise>
                                <a href="<c:url value='/etudiants'><c:param name='q' value='${q}'/><c:param name='filiere' value='${filiereSelectionnee}'/><c:param name='page' value='${p}'/></c:url>">${p}</a>
                            </c:otherwise>
                        </c:choose>
                    </c:forEach>
                    <c:if test="${pageCourante < totalPages}">
                        <a href="<c:url value='/etudiants'><c:param name='q' value='${q}'/><c:param name='filiere' value='${filiereSelectionnee}'/><c:param name='page' value='${pageCourante + 1}'/></c:url>">Suivant &raquo;</a>
                    </c:if>
                </div>
            </c:if>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
