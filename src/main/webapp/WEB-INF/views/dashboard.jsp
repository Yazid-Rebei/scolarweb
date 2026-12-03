<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titrePage" value="Tableau de bord" scope="request"/>
<c:set var="navActive" value="dashboard" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="page-header">
    <div>
        <h1>Tableau de bord académique</h1>
        <p class="subtitle">Indicateurs clés de répartition des effectifs, réussite par module et classement général</p>
    </div>
</div>

<div class="stats-grid">
    <div class="stat-card">
        <div class="stat-label">Étudiants inscrits</div>
        <div class="stat-value">${totalEtudiants}</div>
    </div>
    <div class="stat-card accent-teal">
        <div class="stat-label">Filières actives</div>
        <div class="stat-value">${totalFilieres}</div>
    </div>
    <div class="stat-card accent-amber">
        <div class="stat-label">Modules enseignés</div>
        <div class="stat-value">${totalModules}</div>
    </div>
</div>

<div class="dashboard-columns">
    <div class="card">
        <div class="card-header-bar">
            <h2>Effectifs par filière</h2>
        </div>
        <div class="table-wrapper">
            <table>
                <thead>
                    <tr>
                        <th>Code</th>
                        <th>Filière</th>
                        <th>Effectif</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${etudiantsParFiliere}" var="row">
                        <tr>
                            <td><span class="badge badge-code"><c:out value="${row[0]}"/></span></td>
                            <td><strong><c:out value="${row[1]}"/></strong></td>
                            <td class="tabular"><strong>${row[2]}</strong> étudiant(s)</td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

    <div class="card">
        <div class="card-header-bar">
            <h2>Taux de réussite par module (note &ge; 10)</h2>
        </div>
        <div class="table-wrapper">
            <table>
                <thead>
                    <tr>
                        <th>Module</th>
                        <th>Notes</th>
                        <th>Réussite</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${tauxParModule}" var="row">
                        <tr>
                            <td>
                                <span class="badge badge-code"><c:out value="${row[0]}"/></span>
                                <span style="margin-left: 0.25rem;"><c:out value="${row[1]}"/></span>
                            </td>
                            <td class="tabular">${row[2]}</td>
                            <td class="tabular">
                                <c:choose>
                                    <c:when test="${row[2] == 0}">
                                        <span class="badge badge-encours">Aucune note</span>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="progress-row">
                                            <div class="progress-track">
                                                <div class="progress-fill" style="width: ${row[3]}%;"></div>
                                            </div>
                                            <strong><fmt:formatNumber value="${row[3]}" maxFractionDigits="1" minFractionDigits="1"/> %</strong>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>

<div class="card">
    <div class="card-header-bar">
        <h2>Palmarès &ndash; 5 meilleures moyennes pondérées</h2>
    </div>
    <c:choose>
        <c:when test="${empty meilleuresMoyennes}">
            <div class="empty-state">Aucune note saisie pour le moment.</div>
        </c:when>
        <c:otherwise>
            <div class="table-wrapper">
                <table>
                    <thead>
                        <tr>
                            <th style="width: 80px;">Rang</th>
                            <th>Matricule</th>
                            <th>Étudiant</th>
                            <th>Filière</th>
                            <th>Moyenne générale</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${meilleuresMoyennes}" var="row" varStatus="st">
                            <tr>
                                <td>
                                    <span class="rank-pill ${st.count <= 3 ? 'rank-'.concat(st.count) : ''}">
                                        ${st.count}
                                    </span>
                                </td>
                                <td class="tabular"><span class="badge badge-code"><c:out value="${row[1]}"/></span></td>
                                <td><strong><c:out value="${row[2]}"/></strong> <c:out value="${row[3]}"/></td>
                                <td><span class="badge badge-code"><c:out value="${row[4]}"/></span></td>
                                <td class="tabular">
                                    <span class="badge badge-admis" style="font-size: 0.85rem;">
                                        <fmt:formatNumber value="${row[5]}" minFractionDigits="2" maxFractionDigits="2"/> / 20
                                    </span>
                                </td>
                                <td>
                                    <a class="btn btn-secondary btn-sm"
                                       href="<c:url value='/releve'><c:param name='etudiant' value='${row[0]}'/></c:url>">
                                        Consulter le relevé
                                    </a>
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
