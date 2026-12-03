<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Relevé de notes" scope="request"/>
<c:set var="navActive" value="etudiants" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="card">
    <div class="barre-actions">
        <h1>Relevé de notes</h1>
        <div class="actions-cell">
            <a class="btn btn-sm"
               href="<c:url value='/releve'><c:param name='etudiant' value='${releve.etudiant.id}'/><c:param name='format' value='csv'/></c:url>">
                Exporter CSV
            </a>
            <a class="btn btn-secondary btn-sm" href="<c:url value='/etudiants'/>">Retour</a>
        </div>
    </div>

    <p>
        <strong>Matricule :</strong> <c:out value="${releve.etudiant.matricule}"/> &nbsp;|&nbsp;
        <strong>Étudiant :</strong> <c:out value="${releve.etudiant.nom} ${releve.etudiant.prenom}"/> &nbsp;|&nbsp;
        <strong>Filière :</strong> <c:out value="${releve.etudiant.filiere.code} - ${releve.etudiant.filiere.libelle}"/>
    </p>

    <c:choose>
        <c:when test="${empty releve.modulesFiliere}">
            <p>Aucun module dans cette filière.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                    <tr>
                        <th>Code</th>
                        <th>Module</th>
                        <th>Coefficient</th>
                        <th>Note / 20</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${releve.modulesFiliere}" var="m">
                        <c:set var="noteModule" value="${releve.notesParModule[m.id]}"/>
                        <tr>
                            <td><c:out value="${m.code}"/></td>
                            <td><c:out value="${m.intitule}"/></td>
                            <td>${m.coefficient}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty noteModule}">${noteModule.valeur}</c:when>
                                    <c:otherwise>Non noté</c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>

    <div class="stats">
        <div class="stat-box">
            <strong>Moyenne générale :</strong>
            <c:choose>
                <c:when test="${not empty releve.moyenne}">${releve.moyenne} / 20</c:when>
                <c:otherwise>-</c:otherwise>
            </c:choose>
        </div>
        <div class="stat-box">
            <strong>Décision :</strong>
            <c:choose>
                <c:when test="${releve.decision == 'Admis'}"><span class="decision-admis">Admis</span></c:when>
                <c:when test="${releve.decision == 'Rattrapage'}"><span class="decision-rattrapage">Rattrapage</span></c:when>
                <c:when test="${releve.decision == 'Ajourné'}"><span class="decision-ajourne">Ajourné</span></c:when>
                <c:otherwise><span class="decision-encours">En cours</span></c:otherwise>
            </c:choose>
        </div>
        <div class="stat-box">
            <strong>Mention :</strong> <c:out value="${empty releve.mention ? '-' : releve.mention}"/>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
