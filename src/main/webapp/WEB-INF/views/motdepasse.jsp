<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Changer de mot de passe" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="page-header">
    <div>
        <h1>Changement de mot de passe</h1>
        <p class="subtitle">Compte connecté : <c:out value="${sessionScope.utilisateur.nomComplet} (${sessionScope.utilisateur.login})"/></p>
    </div>
</div>

<div class="card" style="max-width: 520px;">
    <form method="post" action="<c:url value='/mot-de-passe'/>">
        <div class="form-group">
            <label for="ancienMotDePasse">Mot de passe actuel</label>
            <input type="password" id="ancienMotDePasse" name="ancienMotDePasse" autofocus>
            <c:if test="${not empty erreurs['ancienMotDePasse']}">
                <span class="erreur"><c:out value="${erreurs['ancienMotDePasse']}"/></span>
            </c:if>
        </div>

        <div class="form-group">
            <label for="nouveauMotDePasse">Nouveau mot de passe (min. 6 caractères)</label>
            <input type="password" id="nouveauMotDePasse" name="nouveauMotDePasse">
            <c:if test="${not empty erreurs['nouveauMotDePasse']}">
                <span class="erreur"><c:out value="${erreurs['nouveauMotDePasse']}"/></span>
            </c:if>
        </div>

        <div class="form-group">
            <label for="confirmationMotDePasse">Confirmer le nouveau mot de passe</label>
            <input type="password" id="confirmationMotDePasse" name="confirmationMotDePasse">
            <c:if test="${not empty erreurs['confirmationMotDePasse']}">
                <span class="erreur"><c:out value="${erreurs['confirmationMotDePasse']}"/></span>
            </c:if>
        </div>

        <div class="form-actions">
            <button type="submit" class="btn btn-primary">Mettre à jour le mot de passe</button>
            <a class="btn btn-secondary" href="<c:url value='/etudiants'/>">Annuler</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
