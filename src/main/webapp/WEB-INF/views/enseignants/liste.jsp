<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Enseignants" scope="request"/>
<c:set var="navActive" value="enseignants" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="card">
    <div class="barre-actions">
        <h1>Comptes enseignants</h1>
        <a class="btn" href="<c:url value='/enseignants?action=nouveau'/>">+ Ajouter un enseignant</a>
    </div>

    <c:choose>
        <c:when test="${empty enseignants}">
            <p>Aucun compte enseignant enregistré.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                    <tr>
                        <th>Identifiant</th>
                        <th>Nom complet</th>
                        <th>Rôle</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${enseignants}" var="ens">
                        <tr>
                            <td><c:out value="${ens.login}"/></td>
                            <td><c:out value="${ens.nomComplet}"/></td>
                            <td><c:out value="${ens.role}"/></td>
                            <td class="actions-cell">
                                <a class="btn btn-secondary btn-sm"
                                   href="<c:url value='/enseignants'><c:param name='action' value='modifier'/><c:param name='id' value='${ens.id}'/></c:url>">Modifier</a>
                                <button type="button"
                                        class="danger btn-sm"
                                        data-delete-url="<c:url value='/enseignants'/>"
                                        data-delete-id="${ens.id}"
                                        data-delete-label="<c:out value='${ens.nomComplet} (${ens.login})'/>"
                                        onclick="ouvrirModalSuppression(this)">Supprimer</button>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
