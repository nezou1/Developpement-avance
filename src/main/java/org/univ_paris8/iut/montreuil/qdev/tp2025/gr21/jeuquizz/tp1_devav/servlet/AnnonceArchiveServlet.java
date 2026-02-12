package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.servlet;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.service.AnnonceService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "AnnonceArchive", value = "/AnnonceArchive")
public class AnnonceArchiveServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String idParam = request.getParameter("id");
        if (idParam != null && !idParam.isEmpty()) {
            try {
                Long id = Long.parseLong(idParam);
                new AnnonceService().archive(id);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        String redirect = request.getParameter("redirect");
        if ("detail".equals(redirect)) {
            response.sendRedirect(request.getContextPath() + "/AnnonceDetail?id=" + idParam);
        } else {
            response.sendRedirect(request.getContextPath() + "/AnnonceList");
        }
    }
}
