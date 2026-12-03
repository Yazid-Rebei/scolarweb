<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="${enseignant.id == 0 ? 'Nouvel enseignant' : 'Modifier le compte enseignant'}" scope="request"/>
<c:set var="navActive" value="enseignants" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="page-header">
    <div>
        <h1><c:out value="${titrePage}"/></h1>
        <p class="subtitle">Configurez les identifiants de connexion de l'enseignant</p>
    </div>
    <a class="btn btn-secondary" href="<c:url value='/enseignants'/>">&larr; Retour aux enseignants</a>
</div>

<div class="card" style="max-width: 620px;">
    <form method="post" action="<c:url value='/enseignants'/>">
        <input type="hidden" name="action" value="enregistrer">
        <input type="hidden" name="id" value="${enseignant.id}">

        <div class="form-group">
            <label for="login">Identifiant de connexion</label>
            <input type="text" id="login" name="login" maxlength="50"
                   class="${not empty erreurs['login'] ? 'input-invalid' : ''}"
                   value="<c:out value='${enseignant.login}'/>" autofocus>
            <c:if test="${not empty erreurs['login']}">
                <span class="erreur"><c:out value="${erreurs['login']}"/></span>
            </c:if>
        </div>

        <div class="form-group">
            <label for="nomComplet">Nom complet</label>
            <input type="text" id="nomComplet" name="nomComplet" maxlength="100"
                   class="${not empty erreurs['nomComplet'] ? 'input-invalid' : ''}"
                   value="<c:out value='${enseignant.nomComplet}'/>">
            <c:if test="${not empty erreurs['nomComplet']}">
                <span class="erreur"><c:out value="${erreurs['nomComplet']}"/></span>
            </c:if>
        </div>

        <div class="form-group">
            <label for="motDePasse">
                <c:choose>
                    <c:when test="${enseignant.id == 0}">Mot de passe initial <span class="hint-text">(min. 6 caractères)</span></c:when>
                    <c:otherwise>Nouveau mot de passe <span class="hint-text">(laisser vide pour conserver l'actuel)</span></c:otherwise>
                </c:choose>
            </label>
            <input type="password" id="motDePasse" name="motDePasse"
                   class="${not empty erreurs['motDePasse'] ? 'input-invalid' : ''}">
            <c:if test="${not empty erreurs['motDePasse']}">
                <span class="erreur"><c:out value="${erreurs['motDePasse']}"/></span>
            </c:if>
        </div>

        <div class="form-actions">
            <button type="submit" class="btn btn-primary">Enregistrer</button>
            <a class="btn btn-secondary" href="<c:url value='/enseignants'/>">Annuler</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
