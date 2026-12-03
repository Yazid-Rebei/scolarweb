<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="${module.id == 0 ? 'Nouveau module' : 'Modifier le module'}" scope="request"/>
<c:set var="navActive" value="modules" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="page-header">
    <div>
        <h1><c:out value="${titrePage}"/></h1>
        <p class="subtitle">Associez le module à une filière, un coefficient et un enseignant responsable</p>
    </div>
    <a class="btn btn-secondary" href="<c:url value='/modules'/>">&larr; Retour aux modules</a>
</div>

<div class="card" style="max-width: 740px;">
    <form method="post" action="<c:url value='/modules'/>">
        <input type="hidden" name="action" value="enregistrer">
        <input type="hidden" name="id" value="${module.id}">

        <div class="form-grid">
            <div class="form-group">
                <label for="code">Code du module <span class="hint-text">(ex. JAVA, BDD)</span></label>
                <input type="text" id="code" name="code" maxlength="10"
                       class="${not empty erreurs['code'] ? 'input-invalid' : ''}"
                       value="<c:out value='${module.code}'/>" autofocus>
                <c:if test="${not empty erreurs['code']}">
                    <span class="erreur"><c:out value="${erreurs['code']}"/></span>
                </c:if>
            </div>

            <div class="form-group">
                <label for="coefficient">Coefficient <span class="hint-text">(entier de 1 à 6)</span></label>
                <input type="number" id="coefficient" name="coefficient" min="1" max="6" step="1"
                       class="${not empty erreurs['coefficient'] ? 'input-invalid' : ''}"
                       value="<c:out value='${coefficientSaisi}'/>">
                <c:if test="${not empty erreurs['coefficient']}">
                    <span class="erreur"><c:out value="${erreurs['coefficient']}"/></span>
                </c:if>
            </div>
        </div>

        <div class="form-group">
            <label for="intitule">Intitulé complet</label>
            <input type="text" id="intitule" name="intitule" maxlength="100"
                   class="${not empty erreurs['intitule'] ? 'input-invalid' : ''}"
                   value="<c:out value='${module.intitule}'/>">
            <c:if test="${not empty erreurs['intitule']}">
                <span class="erreur"><c:out value="${erreurs['intitule']}"/></span>
            </c:if>
        </div>

        <div class="form-grid">
            <div class="form-group">
                <label for="filiereId">Filière de rattachement</label>
                <select id="filiereId" name="filiereId" class="${not empty erreurs['filiereId'] ? 'input-invalid' : ''}">
                    <option value="">-- Sélectionner une filière --</option>
                    <c:forEach items="${filieres}" var="f">
                        <option value="${f.id}" <c:if test="${module.filiere != null && module.filiere.id == f.id}">selected</c:if>>
                            <c:out value="${f.code} – ${f.libelle}"/>
                        </option>
                    </c:forEach>
                </select>
                <c:if test="${not empty erreurs['filiereId']}">
                    <span class="erreur"><c:out value="${erreurs['filiereId']}"/></span>
                </c:if>
            </div>

            <div class="form-group">
                <label for="enseignantId">Enseignant responsable</label>
                <select id="enseignantId" name="enseignantId" class="${not empty erreurs['enseignantId'] ? 'input-invalid' : ''}">
                    <option value="">-- Sélectionner un enseignant --</option>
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
        </div>

        <div class="form-actions">
            <button type="submit" class="btn btn-primary">Enregistrer le module</button>
            <a class="btn btn-secondary" href="<c:url value='/modules'/>">Annuler</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
