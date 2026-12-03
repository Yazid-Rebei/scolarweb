<%@ page isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Erreur 404" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="card">
    <h1>Erreur 404 - Page introuvable</h1>
    <p>La ressource demandée n'existe pas.</p>
    <p><a class="btn" href="<c:url value='/etudiants'/>">Retour à l'accueil</a></p>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
