<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%!
    private String escapeAttr(Object o) {
        if (o == null) return "";
        return o.toString().replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;");
    }
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Connexion – MasterAnnonce</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
    <script>tailwind.config = { theme: { extend: { fontFamily: { sans: ['Inter', 'system-ui', 'sans-serif'] } } } }</script>
</head>
<body class="min-h-screen bg-gradient-to-br from-slate-50 via-white to-slate-100 text-slate-800 font-sans antialiased flex items-center justify-center">
    <div class="w-full max-w-md px-4">
        <h1 class="text-2xl font-bold text-slate-900 text-center mb-6">MasterAnnonce</h1>
        <% if (request.getAttribute("message") != null) { %>
        <div class="mb-4 rounded-xl bg-red-50 border border-red-200 text-red-700 px-4 py-3 text-sm font-medium">
            <%= request.getAttribute("message") %>
        </div>
        <% } %>
        <section class="rounded-2xl bg-white border border-slate-200/80 shadow-sm p-6">
            <form method="post" action="<%= request.getContextPath() %>/login" class="space-y-4">
                <div>
                    <label for="username" class="block text-sm font-medium text-slate-700 mb-2">Identifiant</label>
                    <input type="text" id="username" name="username" required
                           value="<%= escapeAttr(request.getAttribute("username")) %>"
                           class="w-full rounded-xl border border-slate-200 px-4 py-3 focus:border-emerald-500 focus:ring-2 focus:ring-emerald-500/20 outline-none transition" />
                </div>
                <div>
                    <label for="password" class="block text-sm font-medium text-slate-700 mb-2">Mot de passe</label>
                    <input type="password" id="password" name="password" required
                           class="w-full rounded-xl border border-slate-200 px-4 py-3 focus:border-emerald-500 focus:ring-2 focus:ring-emerald-500/20 outline-none transition" />
                </div>
                <button type="submit" class="w-full rounded-xl bg-emerald-600 text-white px-4 py-3 font-medium hover:bg-emerald-500 transition">Se connecter</button>
            </form>
        </section>
        <p class="text-center text-slate-500 text-sm mt-4">TP AIR #2 – JPA / Hibernate</p>
    </div>
</body>
</html>
