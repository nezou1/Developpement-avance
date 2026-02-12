<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce" %>
<%@ page import="org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.AnnonceStatus" %>
<%@ page import="java.time.ZoneId" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%!
    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<%
    Annonce a = (Annonce) request.getAttribute("annonce");
    if (a == null) {
        response.sendRedirect(request.getContextPath() + "/AnnonceList");
        return;
    }
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.systemDefault());
    String statusLabel = a.getStatus() == AnnonceStatus.DRAFT ? "Brouillon" : (a.getStatus() == AnnonceStatus.PUBLISHED ? "Publié" : "Archivé");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= escapeHtml(a.getTitle()) %> – MasterAnnonce</title>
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

<main class="max-w-3xl mx-auto px-4 sm:px-6 py-10">
    <div class="mb-6">
        <a href="<%= request.getContextPath() %>/AnnonceList" class="text-sm text-slate-500 hover:text-slate-700 inline-flex items-center gap-1">← Retour à la liste</a>
    </div>

    <section class="rounded-2xl bg-white border border-slate-200/80 shadow-sm overflow-hidden">
        <div class="p-6 border-b border-slate-100">
            <h1 class="text-2xl font-bold text-slate-900"><%= escapeHtml(a.getTitle()) %></h1>
            <p class="mt-1 text-slate-500 text-sm">#<%= a.getId() %> — <span class="px-2 py-0.5 rounded text-xs font-medium <%= a.getStatus() == AnnonceStatus.PUBLISHED ? "bg-emerald-100 text-emerald-800" : (a.getStatus() == AnnonceStatus.ARCHIVED ? "bg-slate-200 text-slate-700" : "bg-amber-100 text-amber-800") %>"><%= statusLabel %></span></p>
        </div>
        <div class="p-6 space-y-4">
            <% if (a.getDescription() != null && !a.getDescription().isEmpty()) { %>
            <div>
                <h2 class="text-sm font-semibold text-slate-500 uppercase tracking-wider mb-1">Description</h2>
                <p class="text-slate-700 whitespace-pre-wrap"><%= escapeHtml(a.getDescription()) %></p>
            </div>
            <% } %>
            <div class="grid sm:grid-cols-2 gap-4">
                <% if (a.getAdress() != null && !a.getAdress().isEmpty()) { %>
                <div>
                    <h2 class="text-sm font-semibold text-slate-500 uppercase tracking-wider mb-1">Adresse</h2>
                    <p class="text-slate-700"><%= escapeHtml(a.getAdress()) %></p>
                </div>
                <% } %>
                <% if (a.getMail() != null && !a.getMail().isEmpty()) { %>
                <div>
                    <h2 class="text-sm font-semibold text-slate-500 uppercase tracking-wider mb-1">Contact</h2>
                    <p class="text-slate-700"><a href="mailto:<%= escapeHtml(a.getMail()) %>" class="text-emerald-600 hover:underline"><%= escapeHtml(a.getMail()) %></a></p>
                </div>
                <% } %>
            </div>
            <div class="flex flex-wrap gap-2 text-sm text-slate-500">
                <span>Date : <%= a.getDate() != null ? fmt.format(a.getDate()) : "—" %></span>
                <% if (a.getCategory() != null) { %>
                <span>• Catégorie : <%= escapeHtml(a.getCategory().getLabel()) %></span>
                <% } %>
                <% if (a.getAuthor() != null) { %>
                <span>• Auteur : <%= escapeHtml(a.getAuthor().getUsername()) %></span>
                <% } %>
            </div>
        </div>
        <div class="px-6 py-4 bg-slate-50/80 border-t border-slate-100 flex flex-wrap gap-2">
            <a href="<%= request.getContextPath() %>/AnnonceUpdate?id=<%= a.getId() %>" class="inline-flex items-center rounded-lg px-4 py-2 text-sm font-medium text-emerald-700 bg-emerald-50 hover:bg-emerald-100 transition">Modifier</a>
            <% if (a.getStatus() == AnnonceStatus.DRAFT) { %>
            <form method="post" action="<%= request.getContextPath() %>/AnnoncePublish" class="inline-block">
                <input type="hidden" name="id" value="<%= a.getId() %>" />
                <input type="hidden" name="redirect" value="detail" />
                <button type="submit" class="inline-flex items-center rounded-lg px-4 py-2 text-sm font-medium text-emerald-700 bg-emerald-50 hover:bg-emerald-100 transition">Publier</button>
            </form>
            <% } else if (a.getStatus() == AnnonceStatus.PUBLISHED) { %>
            <form method="post" action="<%= request.getContextPath() %>/AnnonceArchive" class="inline-block">
                <input type="hidden" name="id" value="<%= a.getId() %>" />
                <input type="hidden" name="redirect" value="detail" />
                <button type="submit" class="inline-flex items-center rounded-lg px-4 py-2 text-sm font-medium text-slate-700 bg-slate-100 hover:bg-slate-200 transition">Archiver</button>
            </form>
            <% } %>
            <a href="<%= request.getContextPath() %>/AnnonceDelete?id=<%= a.getId() %>" onclick="return confirm('Supprimer cette annonce ?');" class="inline-flex items-center rounded-lg px-4 py-2 text-sm font-medium text-red-700 bg-red-50 hover:bg-red-100 transition">Supprimer</a>
        </div>
    </section>
</main>
</body>
</html>
