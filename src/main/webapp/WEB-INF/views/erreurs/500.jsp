<%@ page isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Erreur interne (500)" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="card empty-state">
    <h1 style="color: var(--danger); font-size: 2.2rem; margin-bottom: 0.5rem;">Erreur 500 – Erreur interne du serveur</h1>
    <p style="margin-bottom: 1.25rem;">
        Une erreur technique inattendue est survenue lors du traitement de votre requête.
    </p>
    <a class="btn btn-primary" href="<c:url value='/etudiants'/>">Retour à l'accueil</a>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
