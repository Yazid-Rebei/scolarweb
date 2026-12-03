<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Connexion" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="login-wrapper">
    <div class="login-card">
        <div class="login-header">
            <div class="login-crest" aria-hidden="true">
                <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M22 10v6M2 10l10-5 10 5-10 5z"/>
                    <path d="M6 12v5c0 2 3 3 6 3s6-1 6-3v-5"/>
                </svg>
            </div>
            <h1>ScolarWeb</h1>
            <p class="subtitle">Espace numérique de gestion académique et des notes</p>
        </div>

        <c:if test="${not empty erreurGlobale}">
            <div class="alert alert-danger"><c:out value="${erreurGlobale}"/></div>
        </c:if>

        <form method="post" action="<c:url value='/login'/>">
            <div class="form-group">
                <label for="login">Identifiant</label>
                <input type="text" id="login" name="login"
                       class="${not empty erreurs['login'] ? 'input-invalid' : ''}"
                       placeholder="Ex. admin ou kone"
                       value="<c:out value='${loginSaisi}'/>" autofocus autocomplete="username">
                <c:if test="${not empty erreurs['login']}">
                    <span class="erreur"><c:out value="${erreurs['login']}"/></span>
                </c:if>
            </div>

            <div class="form-group">
                <label for="motDePasse">Mot de passe</label>
                <input type="password" id="motDePasse" name="motDePasse"
                       class="${not empty erreurs['motDePasse'] ? 'input-invalid' : ''}"
                       placeholder="Votre mot de passe"
                       autocomplete="current-password">
                <c:if test="${not empty erreurs['motDePasse']}">
                    <span class="erreur"><c:out value="${erreurs['motDePasse']}"/></span>
                </c:if>
            </div>

            <div class="form-actions" style="border-top: none; padding-top: 0.25rem; margin-top: 1rem;">
                <button type="submit" class="btn btn-primary" style="width: 100%; padding: 0.68rem;">
                    Se connecter à l'espace
                </button>
            </div>
        </form>

        <div class="demo-accounts">
            <strong>Comptes de démonstration :</strong><br>
            Administration : <code>admin</code> / <code>admin123</code><br>
            Enseignants : <code>kone</code> / <code>prof123</code> &middot; <code>diallo</code> / <code>prof123</code>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
