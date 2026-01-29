package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.servlet;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.dao.AnnonceDAO;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "AnnonceUpdate", value = "/AnnonceUpdate")
public class AnnonceUpdateServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/AnnonceList");
            return;
        }
        try {
            int id = Integer.parseInt(idParam);
            AnnonceDAO dao = new AnnonceDAO();
            Annonce a = dao.find(id);
            if (a == null) {
                response.sendRedirect(request.getContextPath() + "/AnnonceList");
                return;
            }
            request.setAttribute("annonce", a);
            request.getRequestDispatcher("/annonces/AnnonceUpdate.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/AnnonceList");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/AnnonceList");
            return;
        }

        String title = trimParam(request.getParameter("title"));
        String description = trimParam(request.getParameter("description"));
        String adress = trimParam(request.getParameter("adress"));
        String mail = trimParam(request.getParameter("mail"));

        if (title.isEmpty() || description.isEmpty() || adress.isEmpty() || mail.isEmpty()) {
            try {
                int id = Integer.parseInt(idParam);
                Annonce a = new Annonce();
                a.setId(id);
                a.setTitle(title);
                a.setDescription(description);
                a.setAdress(adress);
                a.setMail(mail);
                request.setAttribute("annonce", a);
                request.setAttribute("message", "Tous les champs sont obligatoires.");
                request.getRequestDispatcher("/annonces/AnnonceUpdate.jsp").forward(request, response);
            } catch (Exception e) {
                response.sendRedirect(request.getContextPath() + "/AnnonceList");
            }
            return;
        }

        try {
            int id = Integer.parseInt(idParam);
            Annonce a = new Annonce(title, description, adress, mail);
            a.setId(id);
            AnnonceDAO dao = new AnnonceDAO();
            dao.update(a);
            response.sendRedirect(request.getContextPath() + "/AnnonceList");
        } catch (Exception e) {
            e.printStackTrace();
            try {
                int id = Integer.parseInt(idParam);
                Annonce a = new Annonce(title, description, adress, mail);
                a.setId(id);
                request.setAttribute("annonce", a);
                request.setAttribute("message", "Erreur : " + e.getMessage());
                request.getRequestDispatcher("/annonces/AnnonceUpdate.jsp").forward(request, response);
            } catch (Exception ex) {
                response.sendRedirect(request.getContextPath() + "/AnnonceList");
            }
        }
    }

    private String trimParam(String s) {
        return s == null ? "" : s.trim();
    }
}
