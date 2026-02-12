package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.servlet;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Category;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.User;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.service.AnnonceService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.ConstraintViolation;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@WebServlet(name = "AnnonceAdd", value = "/AnnonceAdd")
public class AnnonceAddServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = getCurrentUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        AnnonceService service = new AnnonceService();
        request.setAttribute("categories", service.findAllCategories());
        request.getRequestDispatcher("/annonces/AnnonceAdd.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User user = getCurrentUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String title = trimParam(request.getParameter("title"));
        String description = trimParam(request.getParameter("description"));
        String adress = trimParam(request.getParameter("adress"));
        String mail = trimParam(request.getParameter("mail"));
        String categoryIdParam = trimParam(request.getParameter("categoryId"));

        AnnonceService service = new AnnonceService();
        request.setAttribute("categories", service.findAllCategories());
        request.setAttribute("title", title);
        request.setAttribute("description", description);
        request.setAttribute("adress", adress);
        request.setAttribute("mail", mail);
        request.setAttribute("categoryId", categoryIdParam);

        Category category = null;
        if (!categoryIdParam.isEmpty()) {
            Optional<Category> opt = service.findCategoryById(Long.parseLong(categoryIdParam));
            category = opt.orElse(null);
        }

        Annonce annonce = new Annonce(title, description, adress, mail, user, category);
        Set<ConstraintViolation<Annonce>> violations = service.validate(annonce);
        if (!violations.isEmpty()) {
            String messages = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining(", "));
            request.setAttribute("message", "Erreur de validation : " + messages);
            request.getRequestDispatcher("/annonces/AnnonceAdd.jsp").forward(request, response);
            return;
        }

        try {
            service.create(annonce);
            response.sendRedirect(request.getContextPath() + "/AnnonceList");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("message", "Erreur à l'enregistrement : " + e.getMessage());
            request.getRequestDispatcher("/annonces/AnnonceAdd.jsp").forward(request, response);
        }
    }

    private User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return (session != null) ? (User) session.getAttribute("user") : null;
    }

    private String trimParam(String s) {
        return s == null ? "" : s.trim();
    }
}
