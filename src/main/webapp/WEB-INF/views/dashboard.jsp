<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titrePage" value="Tableau de bord" scope="request"/>
<c:set var="navActive" value="dashboard" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="card">
    <h1>Tableau de bord</h1>

    <div class="stats">
        <div class="stat-box"><strong>Étudiants :</strong> ${totalEtudiants}</div>
        <div class="stat-box"><strong>Filières :</strong> ${totalFilieres}</div>
        <div class="stat-box"><strong>Modules :</strong> ${totalModules}</div>
    </div>

    <h2>Nombre d'étudiants par filière</h2>
    <table>
        <thead>
            <tr>
                <th>Code</th>
                <th>Filière</th>
                <th>Nombre d'étudiants</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach items="${etudiantsParFiliere}" var="row">
                <tr>
                    <td><c:out value="${row[0]}"/></td>
                    <td><c:out value="${row[1]}"/></td>
                    <td>${row[2]}</td>
                </tr>
            </c:forEach>
        </tbody>
    </table>

    <h2 style="margin-top: 1.5rem;">Taux de réussite par module (note &ge; 10)</h2>
    <table>
        <thead>
            <tr>
                <th>Code</th>
                <th>Module</th>
                <th>Notes saisies</th>
                <th>Taux de réussite</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach items="${tauxParModule}" var="row">
                <tr>
                    <td><c:out value="${row[0]}"/></td>
                    <td><c:out value="${row[1]}"/></td>
                    <td>${row[2]}</td>
                    <td>
                        <c:choose>
                            <c:when test="${row[2] == 0}">-</c:when>
                            <c:otherwise>
                                <fmt:formatNumber value="${row[3]}" maxFractionDigits="1" minFractionDigits="1"/> %
                            </c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>

    <h2 style="margin-top: 1.5rem;">5 meilleures moyennes</h2>
    <c:choose>
        <c:when test="${empty meilleuresMoyennes}">
            <p>Aucune note saisie.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                    <tr>
                        <th>Rang</th>
                        <th>Matricule</th>
                        <th>Étudiant</th>
                        <th>Filière</th>
                        <th>Moyenne</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${meilleuresMoyennes}" var="row" varStatus="st">
                        <tr>
                            <td>${st.count}</td>
                            <td><c:out value="${row[1]}"/></td>
                            <td><c:out value="${row[2]} ${row[3]}"/></td>
                            <td><c:out value="${row[4]}"/></td>
                            <td><fmt:formatNumber value="${row[5]}" minFractionDigits="2" maxFractionDigits="2"/> / 20</td>
                            <td>
                                <a class="btn btn-secondary btn-sm"
                                   href="<c:url value='/releve'><c:param name='etudiant' value='${row[0]}'/></c:url>">Relevé</a>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
