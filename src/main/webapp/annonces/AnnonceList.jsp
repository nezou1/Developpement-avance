<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce" %>
<%@ page import="org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.AnnonceStatus" %>
<%@ page import="org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Category" %>
<%@ page import="java.time.Instant" %>
<%@ page import="java.time.ZoneId" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ page import="java.net.URLEncoder" %>
<%!
    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<%
    List<Annonce> annonces = (List<Annonce>) request.getAttribute("annonces");
    long totalCount = request.getAttribute("totalCount") != null ? (Long) request.getAttribute("totalCount") : 0;
    int currentPage = request.getAttribute("page") != null ? (Integer) request.getAttribute("page") : 1;
    int pageSize = request.getAttribute("pageSize") != null ? (Integer) request.getAttribute("pageSize") : 10;
    String keyword = (String) request.getAttribute("keyword");
    if (keyword == null) keyword = "";
    Long categoryId = (Long) request.getAttribute("categoryId");
    AnnonceStatus statusFilter = (AnnonceStatus) request.getAttribute("statusFilter");
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.systemDefault());
    int totalPages = (int) Math.ceil((double) totalCount / pageSize);
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Liste des annonces – MasterAnnonce</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="preconnect" href="https://fonts.googleapis.com">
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

<main class="max-w-6xl mx-auto px-4 sm:px-6 py-10">
    <header class="flex flex-wrap items-center justify-between gap-4 mb-6">
        <div>
            <h1 class="text-2xl font-bold text-slate-900">Liste des annonces</h1>
            <p class="text-slate-500 text-sm mt-0.5"><%= totalCount %> annonce(s) au total</p>
        </div>
        <a href="<%= request.getContextPath() %>/AnnonceAdd" class="inline-flex items-center gap-2 rounded-xl bg-emerald-600 text-white px-5 py-2.5 font-medium hover:bg-emerald-500 shadow-sm hover:shadow transition">+ Ajouter une annonce</a>
    </header>

    <form method="get" action="<%= request.getContextPath() %>/AnnonceList" class="mb-6 p-4 rounded-xl bg-white border border-slate-200/80 shadow-sm flex flex-wrap gap-3 items-end">
        <input type="hidden" name="page" value="1" />
        <div class="flex-1 min-w-[120px]">
            <label for="keyword" class="block text-xs font-medium text-slate-500 mb-1">Mot-clé</label>
            <input type="text" id="keyword" name="keyword" value="<%= escapeHtml(keyword) %>" placeholder="Rechercher..."
                   class="w-full rounded-lg border border-slate-200 px-3 py-2 text-sm focus:border-emerald-500 outline-none" />
        </div>
        <div>
            <label for="categoryId" class="block text-xs font-medium text-slate-500 mb-1">Catégorie</label>
            <select id="categoryId" name="categoryId" class="rounded-lg border border-slate-200 px-3 py-2 text-sm focus:border-emerald-500 outline-none">
                <option value="">Toutes</option>
                <% if (categories != null) for (Category c : categories) { %>
                <option value="<%= c.getId() %>" <%= (categoryId != null && categoryId.equals(c.getId())) ? "selected" : "" %>><%= escapeHtml(c.getLabel()) %></option>
                <% } %>
            </select>
        </div>
        <div>
            <label for="status" class="block text-xs font-medium text-slate-500 mb-1">Statut</label>
            <select id="status" name="status" class="rounded-lg border border-slate-200 px-3 py-2 text-sm focus:border-emerald-500 outline-none">
                <option value="">Tous</option>
                <option value="DRAFT" <%= statusFilter == AnnonceStatus.DRAFT ? "selected" : "" %>>Brouillon</option>
                <option value="PUBLISHED" <%= statusFilter == AnnonceStatus.PUBLISHED ? "selected" : "" %>>Publié</option>
                <option value="ARCHIVED" <%= statusFilter == AnnonceStatus.ARCHIVED ? "selected" : "" %>>Archivé</option>
            </select>
        </div>
        <button type="submit" class="rounded-lg bg-slate-700 text-white px-4 py-2 text-sm font-medium hover:bg-slate-600">Filtrer</button>
    </form>

    <section class="rounded-2xl bg-white border border-slate-200/80 shadow-sm overflow-hidden">
        <% if (annonces == null || annonces.isEmpty()) { %>
        <div class="p-12 text-center">
            <p class="text-slate-500 mb-4">Aucune annonce pour le moment.</p>
            <a href="<%= request.getContextPath() %>/AnnonceAdd" class="inline-flex items-center gap-2 rounded-xl bg-emerald-600 text-white px-4 py-2 font-medium hover:bg-emerald-500 transition">Créer la première annonce</a>
        </div>
        <% } else { %>
        <div class="overflow-x-auto">
            <table class="w-full text-left">
                <thead>
                <tr class="border-b border-slate-200 bg-slate-50/80">
                    <th class="px-5 py-4 text-xs font-semibold text-slate-500 uppercase tracking-wider">Id</th>
                    <th class="px-5 py-4 text-xs font-semibold text-slate-500 uppercase tracking-wider">Titre</th>
                    <th class="px-5 py-4 text-xs font-semibold text-slate-500 uppercase tracking-wider hidden lg:table-cell">Description</th>
                    <th class="px-5 py-4 text-xs font-semibold text-slate-500 uppercase tracking-wider">Catégorie</th>
                    <th class="px-5 py-4 text-xs font-semibold text-slate-500 uppercase tracking-wider">Statut</th>
                    <th class="px-5 py-4 text-xs font-semibold text-slate-500 uppercase tracking-wider">Date</th>
                    <th class="px-5 py-4 text-xs font-semibold text-slate-500 uppercase tracking-wider text-right">Actions</th>
                </tr>
                </thead>
                <tbody>
                <% for (int i = 0; i < annonces.size(); i++) {
                    Annonce a = annonces.get(i);
                    String rowClass = i % 2 == 0 ? "bg-white" : "bg-slate-50/30";
                    String statusLabel = a.getStatus() == AnnonceStatus.DRAFT ? "Brouillon" : (a.getStatus() == AnnonceStatus.PUBLISHED ? "Publié" : "Archivé");
                %>
                <tr class="border-b border-slate-100 hover:bg-emerald-50/50 transition <%= rowClass %>">
                    <td class="px-5 py-4 text-slate-400 text-sm font-mono"><%= a.getId() %></td>
                    <td class="px-5 py-4 font-medium text-slate-800"><%= escapeHtml(a.getTitle()) %></td>
                    <td class="px-5 py-4 text-slate-600 text-sm max-w-xs truncate hidden lg:table-cell"><%= escapeHtml(a.getDescription() != null ? a.getDescription() : "") %></td>
                    <td class="px-5 py-4 text-slate-600 text-sm"><%= a.getCategory() != null ? escapeHtml(a.getCategory().getLabel()) : "—" %></td>
                    <td class="px-5 py-4"><span class="px-2 py-0.5 rounded text-xs font-medium <%= a.getStatus() == AnnonceStatus.PUBLISHED ? "bg-emerald-100 text-emerald-800" : (a.getStatus() == AnnonceStatus.ARCHIVED ? "bg-slate-200 text-slate-700" : "bg-amber-100 text-amber-800") %>"><%= statusLabel %></span></td>
                    <td class="px-5 py-4 text-slate-500 text-sm whitespace-nowrap"><%= a.getDate() != null ? fmt.format(a.getDate()) : "" %></td>
                    <td class="px-5 py-4 text-right">
                        <a href="<%= request.getContextPath() %>/AnnonceDetail?id=<%= a.getId() %>" class="inline-flex items-center rounded-lg px-3 py-1.5 text-sm font-medium text-slate-700 bg-slate-100 hover:bg-slate-200 transition mr-1">Détail</a>
                        <a href="<%= request.getContextPath() %>/AnnonceUpdate?id=<%= a.getId() %>" class="inline-flex items-center rounded-lg px-3 py-1.5 text-sm font-medium text-emerald-700 bg-emerald-50 hover:bg-emerald-100 transition mr-1">Modifier</a>
                        <% if (a.getStatus() == AnnonceStatus.DRAFT) { %>
                        <form method="post" action="<%= request.getContextPath() %>/AnnoncePublish" class="inline-block mr-1">
                            <input type="hidden" name="id" value="<%= a.getId() %>" />
                            <button type="submit" class="inline-flex items-center rounded-lg px-3 py-1.5 text-sm font-medium text-emerald-700 bg-emerald-50 hover:bg-emerald-100 transition">Publier</button>
                        </form>
                        <% } else if (a.getStatus() == AnnonceStatus.PUBLISHED) { %>
                        <form method="post" action="<%= request.getContextPath() %>/AnnonceArchive" class="inline-block mr-1">
                            <input type="hidden" name="id" value="<%= a.getId() %>" />
                            <button type="submit" class="inline-flex items-center rounded-lg px-3 py-1.5 text-sm font-medium text-slate-700 bg-slate-100 hover:bg-slate-200 transition">Archiver</button>
                        </form>
                        <% } %>
                        <a href="<%= request.getContextPath() %>/AnnonceDelete?id=<%= a.getId() %>" onclick="return confirm('Supprimer cette annonce ?');" class="inline-flex items-center rounded-lg px-3 py-1.5 text-sm font-medium text-red-700 bg-red-50 hover:bg-red-100 transition">Supprimer</a>
                    </td>
                </tr>
                <% } %>
                </tbody>
            </table>
        </div>
        <% if (totalPages > 1) { %>
        <div class="px-5 py-3 bg-slate-50/80 border-t border-slate-100 flex flex-wrap items-center justify-between gap-2">
            <span class="text-slate-500 text-sm font-medium">Page <%= currentPage %> / <%= totalPages %> — Total : <%= totalCount %> annonce(s)</span>
            <div class="flex gap-2">
                <% if (currentPage > 1) { %>
                <a href="<%= request.getContextPath() %>/AnnonceList?page=<%= currentPage - 1 %>&pageSize=<%= pageSize %><%= keyword.isEmpty() ? "" : "&keyword=" + URLEncoder.encode(keyword, "UTF-8") %><%= categoryId == null ? "" : "&categoryId=" + categoryId %><%= statusFilter == null ? "" : "&status=" + statusFilter %>" class="rounded-lg border border-slate-200 px-3 py-1.5 text-sm font-medium text-slate-700 hover:bg-slate-50">← Préc.</a>
                <% } %>
                <% if (currentPage < totalPages) { %>
                <a href="<%= request.getContextPath() %>/AnnonceList?page=<%= currentPage + 1 %>&pageSize=<%= pageSize %><%= keyword.isEmpty() ? "" : "&keyword=" + URLEncoder.encode(keyword, "UTF-8") %><%= categoryId == null ? "" : "&categoryId=" + categoryId %><%= statusFilter == null ? "" : "&status=" + statusFilter %>" class="rounded-lg border border-slate-200 px-3 py-1.5 text-sm font-medium text-slate-700 hover:bg-slate-50">Suiv. →</a>
                <% } %>
            </div>
        </div>
        <% } else { %>
        <div class="px-5 py-3 bg-slate-50/80 border-t border-slate-100 text-slate-500 text-sm font-medium">Total : <%= totalCount %> annonce(s)</div>
        <% } %>
        <% } %>
    </section>
</main>
</body>
</html>
