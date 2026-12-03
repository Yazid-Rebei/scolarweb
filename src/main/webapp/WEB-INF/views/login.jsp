<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Connexion" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="card" style="max-width: 440px; margin: 2rem auto;">
    <h1>Connexion</h1>

    <c:if test="${not empty erreurGlobale}">
        <p class="flash-erreur"><c:out value="${erreurGlobale}"/></p>
    </c:if>

    <form method="post" action="<c:url value='/login'/>">
        <div class="champ">
            <label for="login">Identifiant</label>
            <input type="text" id="login" name="login" value="<c:out value='${loginSaisi}'/>" autofocus>
            <c:if test="${not empty erreurs['login']}">
                <span class="erreur"><c:out value="${erreurs['login']}"/></span>
            </c:if>
        </div>

        <div class="champ">
            <label for="motDePasse">Mot de passe</label>
            <input type="password" id="motDePasse" name="motDePasse">
            <c:if test="${not empty erreurs['motDePasse']}">
                <span class="erreur"><c:out value="${erreurs['motDePasse']}"/></span>
            </c:if>
        </div>

        <div class="actions">
            <button type="submit">Se connecter</button>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
