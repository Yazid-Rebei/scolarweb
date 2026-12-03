<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="${module.id == 0 ? 'Nouveau module' : 'Modifier le module'}" scope="request"/>
<c:set var="navActive" value="modules" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="card">
    <h1><c:out value="${titrePage}"/></h1>

    <form method="post" action="<c:url value='/modules'/>" class="formulaire">
        <input type="hidden" name="action" value="enregistrer">
        <input type="hidden" name="id" value="${module.id}">

        <div class="champ">
            <label for="code">Code (ex. JAVA, BDD)</label>
            <input type="text" id="code" name="code" maxlength="10" value="<c:out value='${module.code}'/>" autofocus>
            <c:if test="${not empty erreurs['code']}">
                <span class="erreur"><c:out value="${erreurs['code']}"/></span>
            </c:if>
        </div>

        <div class="champ">
            <label for="intitule">Intitulé</label>
            <input type="text" id="intitule" name="intitule" maxlength="100" value="<c:out value='${module.intitule}'/>">
            <c:if test="${not empty erreurs['intitule']}">
                <span class="erreur"><c:out value="${erreurs['intitule']}"/></span>
            </c:if>
        </div>

        <div class="champ">
            <label for="coefficient">Coefficient (1 à 6)</label>
            <input type="number" id="coefficient" name="coefficient" min="1" max="6" step="1"
                   value="<c:out value='${coefficientSaisi}'/>">
            <c:if test="${not empty erreurs['coefficient']}">
                <span class="erreur"><c:out value="${erreurs['coefficient']}"/></span>
            </c:if>
        </div>

        <div class="champ">
            <label for="filiereId">Filière</label>
            <select id="filiereId" name="filiereId">
                <option value="">-- Choisir une filière --</option>
                <c:forEach items="${filieres}" var="f">
                    <option value="${f.id}" <c:if test="${module.filiere != null && module.filiere.id == f.id}">selected</c:if>>
                        <c:out value="${f.code} - ${f.libelle}"/>
                    </option>
                </c:forEach>
            </select>
            <c:if test="${not empty erreurs['filiereId']}">
                <span class="erreur"><c:out value="${erreurs['filiereId']}"/></span>
            </c:if>
        </div>

        <div class="champ">
            <label for="enseignantId">Enseignant responsable</label>
            <select id="enseignantId" name="enseignantId">
                <option value="">-- Choisir un enseignant --</option>
                <c:forEach items="${enseignants}" var="ens">
                    <option value="${ens.id}" <c:if test="${module.enseignant != null && module.enseignant.id == ens.id}">selected</c:if>>
                        <c:out value="${ens.nomComplet} (${ens.login})"/>
                    </option>
                </c:forEach>
            </select>
            <c:if test="${not empty erreurs['enseignantId']}">
                <span class="erreur"><c:out value="${erreurs['enseignantId']}"/></span>
            </c:if>
        </div>

        <div class="actions">
            <button type="submit">Enregistrer</button>
            <a class="btn btn-secondary" href="<c:url value='/modules'/>">Annuler</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
