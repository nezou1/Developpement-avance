<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.User" %>
<%
    User currentUser = null;
    if (request.getSession(false) != null) {
        currentUser = (User) request.getSession(false).getAttribute("user");
    }
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>MasterAnnonce – Accueil</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
    <script>
        tailwind.config = { theme: { extend: { fontFamily: { sans: ['Inter', 'system-ui', 'sans-serif'] } } } }
    </script>
</head>
<body class="min-h-screen bg-gradient-to-br from-slate-50 via-white to-slate-100 text-slate-800 font-sans antialiased">
<nav class="bg-slate-900 text-white shadow-lg">
    <div class="max-w-6xl mx-auto px-4 sm:px-6">
        <div class="flex items-center justify-between h-14">
            <a href="<%= request.getContextPath() %>/" class="text-lg font-semibold tracking-tight text-white hover:text-emerald-400 transition">MasterAnnonce</a>
            <div class="flex items-center gap-1 sm:gap-2">
                <a href="<%= request.getContextPath() %>/" class="px-3 py-2 rounded-md text-sm font-medium text-emerald-400 bg-slate-800/50">Accueil</a>
                <% if (currentUser != null) { %>
                <a href="<%= request.getContextPath() %>/AnnonceList" class="px-3 py-2 rounded-md text-sm font-medium text-slate-300 hover:text-white hover:bg-slate-800 transition">Annonces</a>
                <a href="<%= request.getContextPath() %>/logout" class="px-3 py-2 rounded-md text-sm font-medium text-slate-300 hover:text-white hover:bg-slate-800 transition">Déconnexion</a>
                <% } else { %>
                <a href="<%= request.getContextPath() %>/login" class="px-3 py-2 rounded-md text-sm font-medium bg-emerald-600 text-white hover:bg-emerald-500 transition">Connexion</a>
                <% } %>
            </div>
        </div>
    </div>
</nav>

<main class="max-w-3xl mx-auto px-4 sm:px-6 py-10">
    <header class="text-center mb-10">
        <h1 class="text-4xl font-bold text-slate-900 tracking-tight">MasterAnnonce</h1>
        <p class="mt-2 text-slate-500 text-lg">TP AIR #2 – JPA / Hibernate</p>
    </header>

    <% if (currentUser != null) { %>
    <div class="mb-10 rounded-2xl bg-emerald-50 border border-emerald-200 p-5 text-center">
        <p class="text-emerald-800 font-medium">Connecté en tant que <strong><%= currentUser.getUsername() %></strong></p>
        <a href="<%= request.getContextPath() %>/AnnonceList" class="mt-3 inline-flex items-center gap-2 rounded-xl bg-emerald-600 text-white px-5 py-2.5 font-medium hover:bg-emerald-500 transition">Accéder aux annonces</a>
    </div>
    <% } else { %>
    <div class="mb-10 rounded-2xl bg-white border border-slate-200/80 shadow-sm p-8 text-center">
        <p class="text-slate-600 mb-4">Connectez-vous pour gérer vos annonces.</p>
        <a href="<%= request.getContextPath() %>/login" class="inline-flex items-center gap-2 rounded-xl bg-emerald-600 text-white px-6 py-3 font-medium hover:bg-emerald-500 transition">Se connecter</a>
    </div>
    <% } %>

    <div class="grid sm:grid-cols-2 gap-4 mb-10">
        <a href="hello-servlet" class="group flex items-center gap-4 p-5 rounded-2xl bg-white/80 backdrop-blur border border-slate-200/80 shadow-sm hover:shadow-md hover:border-emerald-200 transition duration-200">
            <span class="flex h-12 w-12 items-center justify-center rounded-xl bg-slate-100 text-slate-600 group-hover:bg-emerald-100 group-hover:text-emerald-600 transition">→</span>
            <div class="text-left">
                <span class="font-semibold text-slate-800 group-hover:text-emerald-700">Hello Servlet</span>
                <p class="text-sm text-slate-500">Exercice 2</p>
            </div>
        </a>
        <a href="test-db" class="group flex items-center gap-4 p-5 rounded-2xl bg-white/80 backdrop-blur border border-slate-200/80 shadow-sm hover:shadow-md hover:border-emerald-200 transition duration-200">
            <span class="flex h-12 w-12 items-center justify-center rounded-xl bg-slate-100 text-slate-600 group-hover:bg-emerald-100 group-hover:text-emerald-600 transition">◉</span>
            <div class="text-left">
                <span class="font-semibold text-slate-800 group-hover:text-emerald-700">Test connexion BDD</span>
                <p class="text-sm text-slate-500">Exercice 4</p>
            </div>
        </a>
    </div>

    <section class="rounded-2xl bg-white border border-slate-200/80 shadow-sm overflow-hidden">
        <div class="px-6 py-4 border-b border-slate-100 bg-slate-50/50">
            <h2 class="text-lg font-semibold text-slate-800">Exercice 3 – Saisissez votre nom</h2>
            <p class="text-sm text-slate-500 mt-0.5">Passage de paramètre</p>
        </div>
        <form method="post" action="hello-servlet" class="p-6 space-y-5">
            <div>
                <label for="nom" class="block text-sm font-medium text-slate-700 mb-2">Votre nom</label>
                <input type="text" id="nom" name="nom" required
                       class="w-full rounded-xl border border-slate-200 px-4 py-3 text-slate-800 placeholder-slate-400 focus:border-emerald-500 focus:ring-2 focus:ring-emerald-500/20 outline-none transition" placeholder="Entrez votre nom" />
            </div>
            <button type="submit" class="w-full sm:w-auto rounded-xl bg-emerald-600 text-white px-6 py-3 font-medium hover:bg-emerald-500 focus:ring-2 focus:ring-emerald-500 focus:ring-offset-2 transition">Envoyer</button>
        </form>
    </section>
</main>
</body>
</html>
