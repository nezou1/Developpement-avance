package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet(name = "helloServlet", value = "/hello-servlet")
public class HelloServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        response.setContentType("text/html; charset=UTF-8");
        String nom = request.getParameter("nom");

        if (nom != null && !nom.isBlank()) {
            PrintWriter out = response.getWriter();
            String ctx = request.getContextPath();
            out.println("<!DOCTYPE html><html lang=\"fr\"><head><meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>Hello</title><script src=\"https://cdn.tailwindcss.com\"></script><link href=\"https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap\" rel=\"stylesheet\"><script>tailwind.config={theme:{extend:{fontFamily:{sans:['Inter','system-ui','sans-serif']}}}}</script></head><body class=\"min-h-screen bg-gradient-to-br from-slate-50 via-white to-slate-100 text-slate-800 font-sans antialiased\"><nav class=\"bg-slate-900 text-white shadow-lg\"><div class=\"max-w-6xl mx-auto px-4 h-14 flex items-center\"><a href=\""+ctx+"/\" class=\"text-lg font-semibold text-white hover:text-emerald-400 transition\">TP AIR #1</a></div></nav><main class=\"max-w-md mx-auto px-4 py-16 text-center\"><div class=\"rounded-2xl bg-white border border-slate-200/80 shadow-sm p-8\"><h1 class=\"text-2xl font-bold text-slate-900 mb-2\">Hello the World " + escapeHtml(nom) + "</h1><p class=\"text-slate-500 text-sm mb-6\">Exercice 3</p><a href=\""+ctx+"/\" class=\"inline-flex items-center rounded-xl bg-emerald-600 text-white px-5 py-2.5 font-medium hover:bg-emerald-500 transition\">← Retour à l'accueil</a></div></main></body></html>");
        } else {
            request.getRequestDispatcher("/index.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html; charset=UTF-8");
        String nom = request.getParameter("nom");
        if (nom == null) nom = "";

        PrintWriter out = response.getWriter();
        String ctx = request.getContextPath();
        out.println("<!DOCTYPE html><html lang=\"fr\"><head><meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>Hello</title><script src=\"https://cdn.tailwindcss.com\"></script><link href=\"https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap\" rel=\"stylesheet\"><script>tailwind.config={theme:{extend:{fontFamily:{sans:['Inter','system-ui','sans-serif']}}}}</script></head><body class=\"min-h-screen bg-gradient-to-br from-slate-50 via-white to-slate-100 text-slate-800 font-sans antialiased\"><nav class=\"bg-slate-900 text-white shadow-lg\"><div class=\"max-w-6xl mx-auto px-4 h-14 flex items-center\"><a href=\""+ctx+"/\" class=\"text-lg font-semibold text-white hover:text-emerald-400 transition\">TP AIR #1</a></div></nav><main class=\"max-w-md mx-auto px-4 py-16 text-center\"><div class=\"rounded-2xl bg-white border border-slate-200/80 shadow-sm p-8\"><h1 class=\"text-2xl font-bold text-slate-900 mb-2\">Hello the World " + escapeHtml(nom) + "</h1><p class=\"text-slate-500 text-sm mb-6\">Exercice 3</p><a href=\""+ctx+"/\" class=\"inline-flex items-center rounded-xl bg-emerald-600 text-white px-5 py-2.5 font-medium hover:bg-emerald-500 transition\">← Retour à l'accueil</a></div></main></body></html>");
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
