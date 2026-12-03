<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titrePage" value="Tableau de bord" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="page-header">
    <div>
        <h1>Tableau de bord académique</h1>
        <p class="subtitle">Synthèse des effectifs, taux de réussite par module et meilleures moyennes</p>
    </div>
</div>

<div class="stats-grid">
    <div class="stat-card">
        <div class="stat-label">Étudiants inscrits</div>
        <div class="stat-value">${totalEtudiants}</div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Filières actives</div>
        <div class="stat-value">${totalFilieres}</div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Modules enseignés</div>
        <div class="stat-value">${totalModules}</div>
    </div>
</div>

<div class="dashboard-columns">
    <div class="card">
        <h2>Nombre d'étudiants par filière</h2>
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
                            <td><c:out value="${row[1]}"/></td>
                            <td><strong>${row[2]}</strong> étudiant(s)</td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

    <div class="card">
        <h2>Taux de réussite par module (note &ge; 10)</h2>
        <div class="table-wrapper">
            <table>
                <thead>
                    <tr>
                        <th>Module</th>
                        <th>Copies notées</th>
                        <th>Taux de réussite</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${tauxParModule}" var="row">
                        <tr>
                            <td>
                                <span class="badge badge-code"><c:out value="${row[0]}"/></span>
                                <c:out value="${row[1]}"/>
                            </td>
                            <td>${row[2]}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${row[2] == 0}">
                                        <span style="color: var(--muted);">Aucune note</span>
                                    </c:when>
                                    <c:otherwise>
                                        <strong><fmt:formatNumber value="${row[3]}" maxFractionDigits="1" minFractionDigits="1"/> %</strong>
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
    <h2>Top 5 des meilleures moyennes générales</h2>
    <c:choose>
        <c:when test="${empty meilleuresMoyennes}">
            <div class="empty-state">Aucune note saisie pour le moment.</div>
        </c:when>
        <c:otherwise>
            <div class="table-wrapper">
                <table>
                    <thead>
                        <tr>
                            <th>Rang</th>
                            <th>Matricule</th>
                            <th>Étudiant</th>
                            <th>Filière</th>
                            <th>Moyenne pondérée</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${meilleuresMoyennes}" var="row" varStatus="st">
                            <tr>
                                <td><strong>#${st.count}</strong></td>
                                <td><span class="badge badge-code"><c:out value="${row[1]}"/></span></td>
                                <td><c:out value="${row[2]} ${row[3]}"/></td>
                                <td><c:out value="${row[4]}"/></td>
                                <td>
                                    <span class="badge badge-admis">
                                        <fmt:formatNumber value="${row[5]}" minFractionDigits="2" maxFractionDigits="2"/> / 20
                                    </span>
                                </td>
                                <td>
                                    <a class="btn btn-secondary btn-sm"
                                       href="<c:url value='/releve'><c:param name='etudiant' value='${row[0]}'/></c:url>">
                                        Voir le relevé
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
