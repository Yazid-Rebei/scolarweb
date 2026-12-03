<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Filières" scope="request"/>
<c:set var="navActive" value="filieres" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="page-header">
    <div>
        <h1>Gestion des filières</h1>
        <p class="subtitle">Administration des cursus et spécialités de l'établissement</p>
    </div>
    <a class="btn btn-primary" href="<c:url value='/filieres?action=nouveau'/>">+ Nouvelle filière</a>
</div>

<div class="card">
    <c:choose>
        <c:when test="${empty filieres}">
            <div class="empty-state">Aucune filière enregistrée.</div>
        </c:when>
        <c:otherwise>
            <div class="table-wrapper">
                <table>
                    <thead>
                        <tr>
                            <th style="width: 140px;">Code</th>
                            <th>Libellé de la filière</th>
                            <th style="width: 230px;">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${filieres}" var="f">
                            <tr>
                                <td><span class="badge badge-code"><c:out value="${f.code}"/></span></td>
                                <td><strong><c:out value="${f.libelle}"/></strong></td>
                                <td class="actions-cell">
                                    <a class="btn btn-secondary btn-sm"
                                       href="<c:url value='/filieres'><c:param name='action' value='modifier'/><c:param name='id' value='${f.id}'/></c:url>">
                                        Modifier
                                    </a>
                                    <button type="button"
                                            class="btn btn-danger btn-sm"
                                            data-delete-url="<c:url value='/filieres'/>"
                                            data-delete-id="${f.id}"
                                            data-delete-label="<c:out value='Filière ${f.code} – ${f.libelle}'/>"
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
