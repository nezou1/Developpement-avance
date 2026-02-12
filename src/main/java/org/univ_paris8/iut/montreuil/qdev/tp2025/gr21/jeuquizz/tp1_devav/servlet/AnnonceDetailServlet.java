package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.servlet;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.service.AnnonceService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

@WebServlet(name = "AnnonceDetail", value = "/AnnonceDetail")
public class AnnonceDetailServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/AnnonceList");
            return;
        }
        Long id;
        try {
            id = Long.parseLong(idParam);
        } catch (NumberFormatException e) {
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
        request.getRequestDispatcher("/annonces/AnnonceDetail.jsp").forward(request, response);
    }
}
