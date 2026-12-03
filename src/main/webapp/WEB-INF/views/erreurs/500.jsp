<%@ page isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Erreur 500" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="card">
    <h1>Erreur 500 - Erreur interne</h1>
    <p>Une erreur technique est survenue sur le serveur.</p>
    <p><a class="btn" href="<c:url value='/etudiants'/>">Retour à l'accueil</a></p>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
