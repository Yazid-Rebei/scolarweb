<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Filières" scope="request"/>
<c:set var="navActive" value="filieres" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="card">
    <div class="barre-actions">
        <h1>Filières</h1>
        <a class="btn" href="<c:url value='/filieres?action=nouveau'/>">+ Ajouter une filière</a>
    </div>

    <c:choose>
        <c:when test="${empty filieres}">
            <p>Aucune filière enregistrée.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                    <tr>
                        <th>Code</th>
                        <th>Libellé</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${filieres}" var="f">
                        <tr>
                            <td><c:out value="${f.code}"/></td>
                            <td><c:out value="${f.libelle}"/></td>
                            <td class="actions-cell">
                                <a class="btn btn-secondary btn-sm"
                                   href="<c:url value='/filieres'><c:param name='action' value='modifier'/><c:param name='id' value='${f.id}'/></c:url>">Modifier</a>
                                <button type="button"
                                        class="danger btn-sm"
                                        data-delete-url="<c:url value='/filieres'/>"
                                        data-delete-id="${f.id}"
                                        data-delete-label="<c:out value='${f.code} - ${f.libelle}'/>"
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
