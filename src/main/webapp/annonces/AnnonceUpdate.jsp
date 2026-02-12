<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce" %>
<%@ page import="org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Category" %>
<%@ page import="java.util.List" %>
<%!
    private String escapeAttr(Object o) {
        if (o == null) return "";
        return o.toString().replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;");
    }
%>
<%
    Annonce a = (Annonce) request.getAttribute("annonce");
    if (a == null) {
        response.sendRedirect(request.getContextPath() + "/AnnonceList");
        return;
    }
    @SuppressWarnings("unchecked")
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    Long currentCategoryId = a.getCategory() != null ? a.getCategory().getId() : null;
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Modifier l'annonce #<%= a.getId() %> – MasterAnnonce</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
    <script>tailwind.config = { theme: { extend: { fontFamily: { sans: ['Inter', 'system-ui', 'sans-serif'] } } } }</script>
</head>
<body class="min-h-screen bg-gradient-to-br from-slate-50 via-white to-slate-100 text-slate-800 font-sans antialiased">
<nav class="bg-slate-900 text-white shadow-lg">
    <div class="max-w-6xl mx-auto px-4 sm:px-6">
        <div class="flex items-center justify-between h-14">
            <a href="<%= request.getContextPath() %>/" class="text-lg font-semibold tracking-tight text-white hover:text-emerald-400 transition">MasterAnnonce</a>
            <div class="flex items-center gap-1 sm:gap-2">
                <a href="<%= request.getContextPath() %>/" class="px-3 py-2 rounded-md text-sm font-medium text-slate-300 hover:text-white hover:bg-slate-800 transition">Accueil</a>
                <a href="<%= request.getContextPath() %>/AnnonceList" class="px-3 py-2 rounded-md text-sm font-medium text-emerald-400 bg-slate-800/50">Annonces</a>
                <a href="<%= request.getContextPath() %>/AnnonceAdd" class="px-3 py-2 rounded-md text-sm font-medium bg-emerald-600 text-white hover:bg-emerald-500 transition">+ Ajouter</a>
                <a href="<%= request.getContextPath() %>/logout" class="px-3 py-2 rounded-md text-sm font-medium text-slate-300 hover:text-white hover:bg-slate-800 transition">Déconnexion</a>
            </div>
        </div>
    </div>
</nav>

<main class="max-w-2xl mx-auto px-4 sm:px-6 py-10">
    <div class="mb-6">
        <a href="<%= request.getContextPath() %>/AnnonceList" class="text-sm text-slate-500 hover:text-slate-700 inline-flex items-center gap-1">← Retour à la liste</a>
        <h1 class="mt-2 text-2xl font-bold text-slate-900">Modifier l'annonce</h1>
        <p class="text-slate-500 text-sm">Annonce #<%= a.getId() %></p>
    </div>

    <% if (request.getAttribute("message") != null) { %>
    <div class="mb-6 rounded-xl bg-red-50 border border-red-200 text-red-700 px-4 py-3 text-sm font-medium flex items-center gap-2">
        <span class="text-red-500">!</span> <%= request.getAttribute("message") %>
    </div>
    <% } %>

    <section class="rounded-2xl bg-white border border-slate-200/80 shadow-sm overflow-hidden">
        <form method="post" action="<%= request.getContextPath() %>/AnnonceUpdate?id=<%= a.getId() %>" class="p-6 space-y-5">
            <input type="hidden" name="id" value="<%= a.getId() %>" />
            <div>
                <label for="title" class="block text-sm font-medium text-slate-700 mb-2">Titre *</label>
                <input type="text" id="title" name="title" maxlength="64" required value="<%= escapeAttr(a.getTitle()) %>"
                       class="w-full rounded-xl border border-slate-200 px-4 py-3 focus:border-emerald-500 focus:ring-2 focus:ring-emerald-500/20 outline-none transition" placeholder="Titre de l'annonce" />
            </div>
            <div>
                <label for="description" class="block text-sm font-medium text-slate-700 mb-2">Description</label>
                <textarea id="description" name="description" rows="4" maxlength="256"
                          class="w-full rounded-xl border border-slate-200 px-4 py-3 focus:border-emerald-500 focus:ring-2 focus:ring-emerald-500/20 outline-none transition resize-y placeholder-slate-400"
                          placeholder="Décrivez votre annonce..."><%= a.getDescription() != null ? escapeAttr(a.getDescription()) : "" %></textarea>
            </div>
            <div>
                <label for="adress" class="block text-sm font-medium text-slate-700 mb-2">Adresse</label>
                <input type="text" id="adress" name="adress" maxlength="64" value="<%= escapeAttr(a.getAdress()) %>"
                       class="w-full rounded-xl border border-slate-200 px-4 py-3 focus:border-emerald-500 focus:ring-2 focus:ring-emerald-500/20 outline-none transition" placeholder="Ville ou adresse" />
            </div>
            <div>
                <label for="mail" class="block text-sm font-medium text-slate-700 mb-2">Mail</label>
                <input type="email" id="mail" name="mail" maxlength="64" value="<%= escapeAttr(a.getMail()) %>"
                       class="w-full rounded-xl border border-slate-200 px-4 py-3 focus:border-emerald-500 focus:ring-2 focus:ring-emerald-500/20 outline-none transition" placeholder="contact@exemple.fr" />
            </div>
            <div>
                <label for="categoryId" class="block text-sm font-medium text-slate-700 mb-2">Catégorie</label>
                <select id="categoryId" name="categoryId" class="w-full rounded-xl border border-slate-200 px-4 py-3 focus:border-emerald-500 focus:ring-2 focus:ring-emerald-500/20 outline-none transition">
                    <option value="">— Aucune —</option>
                    <% if (categories != null) for (Category c : categories) { %>
                    <option value="<%= c.getId() %>" <%= (currentCategoryId != null && currentCategoryId.equals(c.getId())) ? "selected" : "" %>><%= escapeAttr(c.getLabel()) %></option>
                    <% } %>
                </select>
            </div>
            <div class="flex flex-wrap gap-3 pt-2">
                <button type="submit" class="rounded-xl bg-emerald-600 text-white px-6 py-3 font-medium hover:bg-emerald-500 focus:ring-2 focus:ring-emerald-500 focus:ring-offset-2 transition">Enregistrer</button>
                <a href="<%= request.getContextPath() %>/AnnonceList" class="rounded-xl border border-slate-200 px-6 py-3 font-medium text-slate-700 hover:bg-slate-50 transition">Annuler</a>
            </div>
        </form>
    </section>
</main>
</body>
</html>
