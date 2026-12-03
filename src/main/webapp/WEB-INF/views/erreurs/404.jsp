<%@ page isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Page introuvable (404)" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="card empty-state">
    <h1 style="color: var(--primary); font-size: 2.2rem; margin-bottom: 0.5rem;">Erreur 404 – Page introuvable</h1>
    <p style="margin-bottom: 1.25rem;">
        La page ou l'enregistrement demandé n'existe pas ou a été déplacé.
    </p>
    <a class="btn btn-primary" href="<c:url value='/etudiants'/>">Retour à la liste des étudiants</a>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
