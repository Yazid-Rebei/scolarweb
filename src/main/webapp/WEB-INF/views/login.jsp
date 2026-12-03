<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Connexion" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="login-wrapper">
    <div class="login-header">
        <h1>ScolarWeb</h1>
        <p class="subtitle">Portail de gestion pédagogique et des notes</p>
    </div>

    <div class="card">
        <h2>Connexion</h2>

        <c:if test="${not empty erreurGlobale}">
            <div class="alert alert-danger"><c:out value="${erreurGlobale}"/></div>
        </c:if>

        <form method="post" action="<c:url value='/login'/>">
            <div class="form-group">
                <label for="login">Identifiant</label>
                <input type="text" id="login" name="login"
                       value="<c:out value='${loginSaisi}'/>" autofocus autocomplete="username">
                <c:if test="${not empty erreurs['login']}">
                    <span class="erreur"><c:out value="${erreurs['login']}"/></span>
                </c:if>
            </div>

            <div class="form-group">
                <label for="motDePasse">Mot de passe</label>
                <input type="password" id="motDePasse" name="motDePasse" autocomplete="current-password">
                <c:if test="${not empty erreurs['motDePasse']}">
                    <span class="erreur"><c:out value="${erreurs['motDePasse']}"/></span>
                </c:if>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary" style="width: 100%;">Se connecter</button>
            </div>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
