<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Changer de mot de passe" scope="request"/>
<c:set var="navActive" value="compte" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="page-header">
    <div>
        <h1>Sécurité du compte</h1>
        <p class="subtitle">Utilisateur connecté : <strong><c:out value="${sessionScope.utilisateur.nomComplet}"/></strong> (<c:out value="${sessionScope.utilisateur.login}"/>)</p>
    </div>
</div>

<div class="card" style="max-width: 540px;">
    <h2>Modifier mon mot de passe</h2>
    <form method="post" action="<c:url value='/mot-de-passe'/>">
        <div class="form-group">
            <label for="ancienMotDePasse">Mot de passe actuel</label>
            <input type="password" id="ancienMotDePasse" name="ancienMotDePasse"
                   class="${not empty erreurs['ancienMotDePasse'] ? 'input-invalid' : ''}" autofocus>
            <c:if test="${not empty erreurs['ancienMotDePasse']}">
                <span class="erreur"><c:out value="${erreurs['ancienMotDePasse']}"/></span>
            </c:if>
        </div>

        <div class="form-group">
            <label for="nouveauMotDePasse">Nouveau mot de passe <span class="hint-text">(6 caractères minimum)</span></label>
            <input type="password" id="nouveauMotDePasse" name="nouveauMotDePasse"
                   class="${not empty erreurs['nouveauMotDePasse'] ? 'input-invalid' : ''}">
            <c:if test="${not empty erreurs['nouveauMotDePasse']}">
                <span class="erreur"><c:out value="${erreurs['nouveauMotDePasse']}"/></span>
            </c:if>
        </div>

        <div class="form-group">
            <label for="confirmationMotDePasse">Confirmation du nouveau mot de passe</label>
            <input type="password" id="confirmationMotDePasse" name="confirmationMotDePasse"
                   class="${not empty erreurs['confirmationMotDePasse'] ? 'input-invalid' : ''}">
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
