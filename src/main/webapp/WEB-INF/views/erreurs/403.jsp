<%@ page isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Accès refusé (403)" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="card empty-state">
    <h1 style="color: var(--danger); font-size: 2.2rem; margin-bottom: 0.5rem;">Erreur 403 – Accès interdit</h1>
    <p style="margin-bottom: 1.25rem;">
        Vous ne disposez pas des droits nécessaires pour accéder à cette ressource ou modifier ce module.
    </p>
    <a class="btn btn-primary" href="<c:url value='/etudiants'/>">Retour à l'accueil</a>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
