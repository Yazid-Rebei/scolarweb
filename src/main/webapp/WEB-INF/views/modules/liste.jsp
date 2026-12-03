<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Modules" scope="request"/>
<c:set var="navActive" value="modules" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="card">
    <div class="barre-actions">
        <h1>Modules</h1>
        <a class="btn" href="<c:url value='/modules?action=nouveau'/>">+ Ajouter un module</a>
    </div>

    <c:choose>
        <c:when test="${empty modules}">
            <p>Aucun module enregistré.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                    <tr>
                        <th>Code</th>
                        <th>Intitulé</th>
                        <th>Coef.</th>
                        <th>Filière</th>
                        <th>Enseignant</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${modules}" var="m">
                        <tr>
                            <td><c:out value="${m.code}"/></td>
                            <td><c:out value="${m.intitule}"/></td>
                            <td>${m.coefficient}</td>
                            <td><c:out value="${m.filiere.code}"/></td>
                            <td><c:out value="${not empty m.enseignant ? m.enseignant.nomComplet : '-'}"/></td>
                            <td class="actions-cell">
                                <a class="btn btn-secondary btn-sm"
                                   href="<c:url value='/notes'><c:param name='module' value='${m.id}'/><c:param name='format' value='csv'/></c:url>">CSV</a>
                                <a class="btn btn-secondary btn-sm"
                                   href="<c:url value='/modules'><c:param name='action' value='modifier'/><c:param name='id' value='${m.id}'/></c:url>">Modifier</a>
                                <button type="button"
                                        class="danger btn-sm"
                                        data-delete-url="<c:url value='/modules'/>"
                                        data-delete-id="${m.id}"
                                        data-delete-label="<c:out value='${m.code} - ${m.intitule}'/>"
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
