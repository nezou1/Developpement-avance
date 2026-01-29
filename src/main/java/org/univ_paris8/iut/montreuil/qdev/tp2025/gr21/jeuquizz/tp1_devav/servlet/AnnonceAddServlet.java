package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.servlet;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.dao.AnnonceDAO;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "AnnonceAdd", value = "/AnnonceAdd")
public class AnnonceAddServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/annonces/AnnonceAdd.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String title = trimParam(request.getParameter("title"));
        String description = trimParam(request.getParameter("description"));
        String adress = trimParam(request.getParameter("adress"));
        String mail = trimParam(request.getParameter("mail"));

        if (title.isEmpty() || description.isEmpty() || adress.isEmpty() || mail.isEmpty()) {
            request.setAttribute("message", "Tous les champs sont obligatoires.");
            request.setAttribute("title", title);
            request.setAttribute("description", description);
            request.setAttribute("adress", adress);
            request.setAttribute("mail", mail);
            request.getRequestDispatcher("/annonces/AnnonceAdd.jsp").forward(request, response);
            return;
        }

        try {
            Annonce a = new Annonce(title, description, adress, mail);
            AnnonceDAO dao = new AnnonceDAO();
            dao.create(a);
            response.sendRedirect(request.getContextPath() + "/AnnonceList");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("message", "Erreur à l'enregistrement : " + e.getMessage());
            request.setAttribute("title", title);
            request.setAttribute("description", description);
            request.setAttribute("adress", adress);
            request.setAttribute("mail", mail);
            request.getRequestDispatcher("/annonces/AnnonceAdd.jsp").forward(request, response);
        }
    }

    private String trimParam(String s) {
        return s == null ? "" : s.trim();
    }
}
