<%@ page isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Erreur 403" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="card">
    <h1>Erreur 403 - Accès interdit</h1>
    <p>Vous n'avez pas les droits nécessaires pour accéder à cette page ou à ce module.</p>
    <p><a class="btn" href="<c:url value='/etudiants'/>">Retour à l'accueil</a></p>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
