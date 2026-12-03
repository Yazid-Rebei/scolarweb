<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Modules" scope="request"/>
<c:set var="navActive" value="modules" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="page-header">
    <div>
        <h1>Catalogue des modules</h1>
        <p class="subtitle">Configuration des matières, coefficients et enseignants responsables</p>
    </div>
    <a class="btn btn-primary" href="<c:url value='/modules?action=nouveau'/>">+ Nouveau module</a>
</div>

<div class="card">
    <c:choose>
        <c:when test="${empty modules}">
            <div class="empty-state">Aucun module enregistré.</div>
        </c:when>
        <c:otherwise>
            <div class="table-wrapper">
                <table>
                    <thead>
                        <tr>
                            <th>Code</th>
                            <th>Intitulé du module</th>
                            <th>Coef.</th>
                            <th>Filière</th>
                            <th>Enseignant responsable</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${modules}" var="m">
                            <tr>
                                <td><span class="badge badge-code"><c:out value="${m.code}"/></span></td>
                                <td><strong><c:out value="${m.intitule}"/></strong></td>
                                <td class="tabular"><strong>${m.coefficient}</strong></td>
                                <td>
                                    <span class="badge badge-code"><c:out value="${m.filiere.code}"/></span>
                                    <span style="color: var(--text-secondary); margin-left: 0.25rem;"><c:out value="${m.filiere.libelle}"/></span>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty m.enseignant}">
                                            <c:out value="${m.enseignant.nomComplet}"/>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-encours">Non assigné</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="actions-cell">
                                    <a class="btn btn-secondary btn-sm"
                                       href="<c:url value='/notes'><c:param name='module' value='${m.id}'/><c:param name='format' value='csv'/></c:url>">
                                        CSV Notes
                                    </a>
                                    <a class="btn btn-secondary btn-sm"
                                       href="<c:url value='/modules'><c:param name='action' value='modifier'/><c:param name='id' value='${m.id}'/></c:url>">
                                        Modifier
                                    </a>
                                    <button type="button"
                                            class="btn btn-danger btn-sm"
                                            data-delete-url="<c:url value='/modules'/>"
                                            data-delete-id="${m.id}"
                                            data-delete-label="<c:out value='Module ${m.code} – ${m.intitule}'/>"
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
