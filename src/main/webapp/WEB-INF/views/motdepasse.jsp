<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Mot de passe" scope="request"/>
<c:set var="navActive" value="compte" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="card">
    <h1>Changer mon mot de passe</h1>

    <form method="post" action="<c:url value='/mot-de-passe'/>" class="formulaire">
        <div class="champ">
            <label for="ancienMotDePasse">Mot de passe actuel</label>
            <input type="password" id="ancienMotDePasse" name="ancienMotDePasse" autofocus>
            <c:if test="${not empty erreurs['ancienMotDePasse']}">
                <span class="erreur"><c:out value="${erreurs['ancienMotDePasse']}"/></span>
            </c:if>
        </div>

        <div class="champ">
            <label for="nouveauMotDePasse">Nouveau mot de passe (min. 6 caractères)</label>
            <input type="password" id="nouveauMotDePasse" name="nouveauMotDePasse">
            <c:if test="${not empty erreurs['nouveauMotDePasse']}">
                <span class="erreur"><c:out value="${erreurs['nouveauMotDePasse']}"/></span>
            </c:if>
        </div>

        <div class="champ">
            <label for="confirmationMotDePasse">Confirmer le nouveau mot de passe</label>
            <input type="password" id="confirmationMotDePasse" name="confirmationMotDePasse">
            <c:if test="${not empty erreurs['confirmationMotDePasse']}">
                <span class="erreur"><c:out value="${erreurs['confirmationMotDePasse']}"/></span>
            </c:if>
        </div>

        <div class="actions">
            <button type="submit">Enregistrer</button>
            <a class="btn btn-secondary" href="<c:url value='/etudiants'/>">Annuler</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
