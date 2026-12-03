<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="${filiere.id == 0 ? 'Nouvelle filière' : 'Modifier la filière'}" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="page-header">
    <div>
        <h1><c:out value="${titrePage}"/></h1>
    </div>
    <a class="btn btn-secondary" href="<c:url value='/filieres'/>">Retour à la liste</a>
</div>

<div class="card" style="max-width: 620px;">
    <form method="post" action="<c:url value='/filieres'/>">
        <input type="hidden" name="action" value="enregistrer">
        <input type="hidden" name="id" value="${filiere.id}">

        <div class="form-group">
            <label for="code">Code de la filière (ex. GL, RT)</label>
            <input type="text" id="code" name="code" maxlength="10"
                   value="<c:out value='${filiere.code}'/>" autofocus>
            <c:if test="${not empty erreurs['code']}">
                <span class="erreur"><c:out value="${erreurs['code']}"/></span>
            </c:if>
        </div>

        <div class="form-group">
            <label for="libelle">Libellé complet</label>
            <input type="text" id="libelle" name="libelle" maxlength="100"
                   value="<c:out value='${filiere.libelle}'/>">
            <c:if test="${not empty erreurs['libelle']}">
                <span class="erreur"><c:out value="${erreurs['libelle']}"/></span>
            </c:if>
        </div>

        <div class="form-actions">
            <button type="submit" class="btn btn-primary">Enregistrer</button>
            <a class="btn btn-secondary" href="<c:url value='/filieres'/>">Annuler</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
