<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Modules" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="page-header">
    <div>
        <h1>Gestion des modules</h1>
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
                            <th>Intitulé</th>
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
                                <td><c:out value="${m.intitule}"/></td>
                                <td><strong>${m.coefficient}</strong></td>
                                <td><c:out value="${m.filiere.code} – ${m.filiere.libelle}"/></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty m.enseignant}">
                                            <c:out value="${m.enseignant.nomComplet}"/>
                                        </c:when>
                                        <c:otherwise>
                                            <span style="color: var(--muted);">Non assigné</span>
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
                                    <form class="inline-form" method="post" action="<c:url value='/modules'/>"
                                          onsubmit="return confirm('Confirmer la suppression de ce module ?');">
                                        <input type="hidden" name="action" value="supprimer">
                                        <input type="hidden" name="id" value="${m.id}">
                                        <button type="submit" class="btn btn-danger btn-sm">Supprimer</button>
                                    </form>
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
