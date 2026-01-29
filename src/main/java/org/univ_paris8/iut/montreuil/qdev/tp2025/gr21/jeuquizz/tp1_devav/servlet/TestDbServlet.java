package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.servlet;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.db.ConnectionDB;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Exercice 4 : test de la connexion à la base MasterAnnonce.
 */
@WebServlet(name = "testDbServlet", value = "/test-db")
public class TestDbServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html; charset=UTF-8");
        PrintWriter out = response.getWriter();
        String ctx = request.getContextPath();
        out.println("<!DOCTYPE html><html lang=\"fr\"><head><meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>Test BDD</title><script src=\"https://cdn.tailwindcss.com\"></script><link href=\"https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap\" rel=\"stylesheet\"><script>tailwind.config={theme:{extend:{fontFamily:{sans:['Inter','system-ui','sans-serif']}}}}</script></head><body class=\"min-h-screen bg-gradient-to-br from-slate-50 via-white to-slate-100 text-slate-800 font-sans antialiased\"><nav class=\"bg-slate-900 text-white shadow-lg\"><div class=\"max-w-6xl mx-auto px-4 flex items-center justify-between h-14\"><a href=\""+ctx+"/\" class=\"text-lg font-semibold text-white hover:text-emerald-400 transition\">TP AIR #1</a><a href=\""+ctx+"/\" class=\"text-sm text-slate-300 hover:text-white\">Accueil</a></div></nav><main class=\"max-w-xl mx-auto px-4 py-10\"><div class=\"mb-6\"><h1 class=\"text-2xl font-bold text-slate-900\">Test connexion BDD</h1><p class=\"text-slate-500 text-sm mt-0.5\">Exercice 4 – MasterAnnonce</p></div><div class=\"rounded-2xl bg-white border border-slate-200/80 shadow-sm overflow-hidden\"><div class=\"p-6 space-y-4\">");

        try {
            Connection conn = ConnectionDB.getInstance();
            if (conn == null || conn.isClosed()) {
                out.println("<div class=\"rounded-xl bg-red-50 border border-red-200 text-red-700 px-4 py-3 text-sm font-medium\">Connexion non disponible.</div>");
            } else {
                out.println("<div class=\"rounded-xl bg-emerald-50 border border-emerald-200 text-emerald-800 px-4 py-3 text-sm font-medium flex items-center gap-2\"><span class=\"text-emerald-500\">✓</span> Connexion à MasterAnnonce : OK</div>");
                try (Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery("SELECT COUNT(*) AS n FROM annonce")) {
                    if (rs.next()) {
                        out.println("<p class=\"text-slate-600\">Nombre d'annonces en base : <strong class=\"text-slate-900\">" + rs.getInt("n") + "</strong></p>");
                    }
                }
            }
        } catch (Exception e) {
            out.println("<div class=\"rounded-xl bg-red-50 border border-red-200 text-red-700 px-4 py-3 text-sm\">Erreur : " + escapeHtml(e.getMessage()) + "</div>");
            out.println("<p class=\"text-slate-500 text-sm\">Vérifiez : PostgreSQL démarré, base MasterAnnonce créée, table annonce créée, url/user/passwd dans ConnectionDB.java</p>");
        }

        out.println("</div></div><p class=\"mt-6\"><a href='"+ctx+"/' class=\"inline-flex items-center rounded-xl border border-slate-200 px-4 py-2 text-slate-700 font-medium hover:bg-slate-50 transition\">← Retour à l'accueil</a></p></main></body></html>");
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
