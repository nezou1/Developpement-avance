<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%!
    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<%
    @SuppressWarnings("unchecked")
    List<Annonce> annonces = (List<Annonce>) request.getAttribute("annonces");
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Liste des annonces – TP AIR #1</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
    <script>tailwind.config = { theme: { extend: { fontFamily: { sans: ['Inter', 'system-ui', 'sans-serif'] } } } }</script>
</head>
<body class="min-h-screen bg-gradient-to-br from-slate-50 via-white to-slate-100 text-slate-800 font-sans antialiased">
<nav class="bg-slate-900 text-white shadow-lg">
    <div class="max-w-6xl mx-auto px-4 sm:px-6">
        <div class="flex items-center justify-between h-14">
            <a href="<%= request.getContextPath() %>/" class="text-lg font-semibold tracking-tight text-white hover:text-emerald-400 transition">TP AIR #1</a>
            <div class="flex items-center gap-1 sm:gap-2">
                <a href="<%= request.getContextPath() %>/" class="px-3 py-2 rounded-md text-sm font-medium text-slate-300 hover:text-white hover:bg-slate-800 transition">Accueil</a>
                <a href="<%= request.getContextPath() %>/AnnonceList" class="px-3 py-2 rounded-md text-sm font-medium text-emerald-400 bg-slate-800/50">Annonces</a>
                <a href="<%= request.getContextPath() %>/AnnonceAdd" class="px-3 py-2 rounded-md text-sm font-medium bg-emerald-600 text-white hover:bg-emerald-500 transition">+ Ajouter</a>
                <a href="<%= request.getContextPath() %>/test-db" class="px-3 py-2 rounded-md text-sm font-medium text-slate-300 hover:text-white hover:bg-slate-800 transition">Test BDD</a>
            </div>
        </div>
    </div>
</nav>

<main class="max-w-6xl mx-auto px-4 sm:px-6 py-10">
    <header class="flex flex-wrap items-center justify-between gap-4 mb-6">
        <div>
            <h1 class="text-2xl font-bold text-slate-900">Liste des annonces</h1>
            <p class="text-slate-500 text-sm mt-0.5"><% if (annonces != null && !annonces.isEmpty()) { %><%= annonces.size() %> annonce(s)<% } else { %>Aucune annonce<% } %></p>
        </div>
        <a href="<%= request.getContextPath() %>/AnnonceAdd" class="inline-flex items-center gap-2 rounded-xl bg-emerald-600 text-white px-5 py-2.5 font-medium hover:bg-emerald-500 shadow-sm hover:shadow transition">+ Ajouter une annonce</a>
    </header>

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
                    <th class="px-5 py-4 text-xs font-semibold text-slate-500 uppercase tracking-wider">Adresse</th>
                    <th class="px-5 py-4 text-xs font-semibold text-slate-500 uppercase tracking-wider hidden md:table-cell">Mail</th>
                    <th class="px-5 py-4 text-xs font-semibold text-slate-500 uppercase tracking-wider">Date</th>
                    <th class="px-5 py-4 text-xs font-semibold text-slate-500 uppercase tracking-wider text-right">Actions</th>
                </tr>
                </thead>
                <tbody>
                <% for (int i = 0; i < annonces.size(); i++) {
                    Annonce a = annonces.get(i);
                    String rowClass = i % 2 == 0 ? "bg-white" : "bg-slate-50/30";
                %>
                <tr class="border-b border-slate-100 hover:bg-emerald-50/50 transition <%= rowClass %>">
                    <td class="px-5 py-4 text-slate-400 text-sm font-mono"><%= a.getId() %></td>
                    <td class="px-5 py-4 font-medium text-slate-800"><%= escapeHtml(a.getTitle()) %></td>
                    <td class="px-5 py-4 text-slate-600 text-sm max-w-xs truncate hidden lg:table-cell"><%= escapeHtml(a.getDescription() != null ? a.getDescription() : "") %></td>
                    <td class="px-5 py-4 text-slate-600 text-sm"><%= escapeHtml(a.getAdress() != null ? a.getAdress() : "") %></td>
                    <td class="px-5 py-4 text-slate-600 text-sm hidden md:table-cell"><%= escapeHtml(a.getMail() != null ? a.getMail() : "") %></td>
                    <td class="px-5 py-4 text-slate-500 text-sm whitespace-nowrap"><%= a.getDate() != null ? a.getDate().format(fmt) : "" %></td>
                    <td class="px-5 py-4 text-right">
                        <a href="<%= request.getContextPath() %>/AnnonceUpdate?id=<%= a.getId() %>" class="inline-flex items-center rounded-lg px-3 py-1.5 text-sm font-medium text-emerald-700 bg-emerald-50 hover:bg-emerald-100 transition mr-1">Modifier</a>
                        <a href="<%= request.getContextPath() %>/AnnonceDelete?id=<%= a.getId() %>" onclick="return confirm('Supprimer cette annonce ?');" class="inline-flex items-center rounded-lg px-3 py-1.5 text-sm font-medium text-red-700 bg-red-50 hover:bg-red-100 transition">Supprimer</a>
                    </td>
                </tr>
                <% } %>
                </tbody>
            </table>
        </div>
        <div class="px-5 py-3 bg-slate-50/80 border-t border-slate-100 text-slate-500 text-sm font-medium">Total : <%= annonces.size() %> annonce(s)</div>
        <% } %>
    </section>
</main>
</body>
</html>
