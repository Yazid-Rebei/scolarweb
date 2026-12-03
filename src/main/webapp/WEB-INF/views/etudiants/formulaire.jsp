<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="${etudiant.id == 0 ? 'Nouvel étudiant' : 'Modifier la fiche étudiant'}" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/entete.jspf" %>

<div class="page-header">
    <div>
        <h1><c:out value="${titrePage}"/></h1>
    </div>
    <a class="btn btn-secondary" href="<c:url value='/etudiants'/>">Retour à la liste</a>
</div>

<div class="card" style="max-width: 760px;">
    <form method="post" action="<c:url value='/etudiants'/>">
        <input type="hidden" name="action" value="enregistrer">
        <input type="hidden" name="id" value="${etudiant.id}">

        <div class="form-grid">
            <div class="form-group">
                <label for="matricule">Matricule (format ETU + 5 chiffres)</label>
                <input type="text" id="matricule" name="matricule" maxlength="8"
                       placeholder="ETU00042" value="<c:out value='${etudiant.matricule}'/>">
                <c:if test="${not empty erreurs['matricule']}">
                    <span class="erreur"><c:out value="${erreurs['matricule']}"/></span>
                </c:if>
            </div>

            <div class="form-group">
                <label for="filiereId">Filière</label>
                <select id="filiereId" name="filiereId">
                    <option value="">-- Sélectionner une filière --</option>
                    <c:forEach items="${filieres}" var="f">
                        <option value="${f.id}" <c:if test="${etudiant.filiere != null && etudiant.filiere.id == f.id}">selected</c:if>>
                            <c:out value="${f.code} – ${f.libelle}"/>
                        </option>
                    </c:forEach>
                </select>
                <c:if test="${not empty erreurs['filiereId']}">
                    <span class="erreur"><c:out value="${erreurs['filiereId']}"/></span>
                </c:if>
            </div>

            <div class="form-group">
                <label for="nom">Nom</label>
                <input type="text" id="nom" name="nom" maxlength="50"
                       value="<c:out value='${etudiant.nom}'/>">
                <c:if test="${not empty erreurs['nom']}">
                    <span class="erreur"><c:out value="${erreurs['nom']}"/></span>
                </c:if>
            </div>

            <div class="form-group">
                <label for="prenom">Prénom</label>
                <input type="text" id="prenom" name="prenom" maxlength="50"
                       value="<c:out value='${etudiant.prenom}'/>">
                <c:if test="${not empty erreurs['prenom']}">
                    <span class="erreur"><c:out value="${erreurs['prenom']}"/></span>
                </c:if>
            </div>

            <div class="form-group">
                <label for="email">Adresse e-mail</label>
                <input type="email" id="email" name="email" maxlength="100"
                       value="<c:out value='${etudiant.email}'/>">
                <c:if test="${not empty erreurs['email']}">
                    <span class="erreur"><c:out value="${erreurs['email']}"/></span>
                </c:if>
            </div>

            <div class="form-group">
                <label for="dateNaissance">Date de naissance</label>
                <input type="date" id="dateNaissance" name="dateNaissance"
                       value="<c:out value='${dateNaissanceSaisie}'/>">
                <c:if test="${not empty erreurs['dateNaissance']}">
                    <span class="erreur"><c:out value="${erreurs['dateNaissance']}"/></span>
                </c:if>
            </div>
        </div>

        <div class="form-actions">
            <button type="submit" class="btn btn-primary">Enregistrer</button>
            <a class="btn btn-secondary" href="<c:url value='/etudiants'/>">Annuler</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/views/fragments/pied.jspf" %>
