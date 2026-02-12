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

@WebServlet(name = "AnnonceUpdate", value = "/AnnonceUpdate")
public class AnnonceUpdateServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/AnnonceList");
            return;
        }
        Long id = parseLong(idParam);
        if (id == null) {
            response.sendRedirect(request.getContextPath() + "/AnnonceList");
            return;
        }
        AnnonceService service = new AnnonceService();
        Optional<Annonce> opt = service.findByIdWithAuthorAndCategory(id);
        if (opt.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/AnnonceList");
            return;
        }
        request.setAttribute("annonce", opt.get());
        request.setAttribute("categories", service.findAllCategories());
        request.getRequestDispatcher("/annonces/AnnonceUpdate.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User user = getCurrentUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/AnnonceList");
            return;
        }
        Long id = parseLong(idParam);
        if (id == null) {
            response.sendRedirect(request.getContextPath() + "/AnnonceList");
            return;
        }

        String title = trimParam(request.getParameter("title"));
        String description = trimParam(request.getParameter("description"));
        String adress = trimParam(request.getParameter("adress"));
        String mail = trimParam(request.getParameter("mail"));
        String categoryIdParam = trimParam(request.getParameter("categoryId"));

        AnnonceService service = new AnnonceService();
        Optional<Annonce> opt = service.findByIdWithAuthorAndCategory(id);
        if (opt.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/AnnonceList");
            return;
        }

        Annonce annonce = opt.get();
        annonce.setTitle(title);
        annonce.setDescription(description);
        annonce.setAdress(adress);
        annonce.setMail(mail);
        Category category = null;
        if (!categoryIdParam.isEmpty()) {
            Optional<Category> catOpt = service.findCategoryById(Long.parseLong(categoryIdParam));
            category = catOpt.orElse(null);
        }
        annonce.setCategory(category);

        Set<ConstraintViolation<Annonce>> violations = service.validate(annonce);
        if (!violations.isEmpty()) {
            String messages = violations.stream().map(ConstraintViolation::getMessage).collect(Collectors.joining(", "));
            request.setAttribute("annonce", annonce);
            request.setAttribute("categories", service.findAllCategories());
            request.setAttribute("message", "Erreur de validation : " + messages);
            request.getRequestDispatcher("/annonces/AnnonceUpdate.jsp").forward(request, response);
            return;
        }

        try {
            service.update(annonce);
            response.sendRedirect(request.getContextPath() + "/AnnonceList");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("annonce", annonce);
            request.setAttribute("categories", service.findAllCategories());
            request.setAttribute("message", "Erreur : " + e.getMessage());
            request.getRequestDispatcher("/annonces/AnnonceUpdate.jsp").forward(request, response);
        }
    }

    private User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return (session != null) ? (User) session.getAttribute("user") : null;
    }

    private String trimParam(String s) {
        return s == null ? "" : s.trim();
    }

    private Long parseLong(String s) {
        if (s == null || s.isEmpty()) return null;
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
