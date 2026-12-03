<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Enseignants" scope="request"/>
<c:set var="navActive" value="enseignants" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="page-header">
    <div>
        <h1>Corps enseignant</h1>
        <p class="subtitle">Gestion des comptes d'accès des enseignants responsables de modules</p>
    </div>
    <a class="btn btn-primary" href="<c:url value='/enseignants?action=nouveau'/>">+ Nouvel enseignant</a>
</div>

<div class="card">
    <c:choose>
        <c:when test="${empty enseignants}">
            <div class="empty-state">Aucun compte enseignant enregistré.</div>
        </c:when>
        <c:otherwise>
            <div class="table-wrapper">
                <table>
                    <thead>
                        <tr>
                            <th>Identifiant</th>
                            <th>Nom complet</th>
                            <th>Rôle</th>
                            <th style="width: 230px;">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${enseignants}" var="ens">
                            <tr>
                                <td><span class="badge badge-code"><c:out value="${ens.login}"/></span></td>
                                <td><strong><c:out value="${ens.nomComplet}"/></strong></td>
                                <td><span class="badge badge-admis"><c:out value="${ens.role}"/></span></td>
                                <td class="actions-cell">
                                    <a class="btn btn-secondary btn-sm"
                                       href="<c:url value='/enseignants'><c:param name='action' value='modifier'/><c:param name='id' value='${ens.id}'/></c:url>">
                                        Modifier
                                    </a>
                                    <button type="button"
                                            class="btn btn-danger btn-sm"
                                            data-delete-url="<c:url value='/enseignants'/>"
                                            data-delete-id="${ens.id}"
                                            data-delete-label="<c:out value='Compte enseignant ${ens.nomComplet} (${ens.login})'/>"
                                            onclick="ouvrirModalSuppression(this)">
                                        Supprimer
                                    </button>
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
