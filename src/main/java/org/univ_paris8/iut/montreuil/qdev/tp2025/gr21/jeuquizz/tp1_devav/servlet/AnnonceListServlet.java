package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.servlet;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.AnnonceStatus;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.service.AnnonceService;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.service.AnnonceService.SearchResult;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "AnnonceList", value = "/AnnonceList")
public class AnnonceListServlet extends HttpServlet {

    private static final int DEFAULT_PAGE_SIZE = 10;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        AnnonceService service = new AnnonceService();
        String keyword = trimParam(request.getParameter("keyword"));
        String categoryIdParam = trimParam(request.getParameter("categoryId"));
        String statusParam = trimParam(request.getParameter("status"));
        int page = parsePositiveInt(request.getParameter("page"), 1);
        int pageSize = parsePositiveInt(request.getParameter("pageSize"), DEFAULT_PAGE_SIZE);

        Long categoryId = categoryIdParam.isEmpty() ? null : parseLong(categoryIdParam);
        AnnonceStatus status = parseStatus(statusParam);

        SearchResult<Annonce> result = service.search(keyword.isEmpty() ? null : keyword, categoryId, status, page, pageSize);

        request.setAttribute("annonces", result.getItems());
        request.setAttribute("totalCount", result.getTotalCount());
        request.setAttribute("page", page);
        request.setAttribute("pageSize", pageSize);
        request.setAttribute("keyword", keyword);
        request.setAttribute("categoryId", categoryId);
        request.setAttribute("statusFilter", status);
        request.setAttribute("categories", service.findAllCategories());
        request.getRequestDispatcher("/annonces/AnnonceList.jsp").forward(request, response);
    }

    private String trimParam(String s) {
        return s == null ? "" : s.trim();
    }

    private int parsePositiveInt(String s, int defaultValue) {
        if (s == null || s.isEmpty()) return defaultValue;
        try {
            int v = Integer.parseInt(s);
            return v < 1 ? defaultValue : v;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private Long parseLong(String s) {
        if (s == null || s.isEmpty()) return null;
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private AnnonceStatus parseStatus(String s) {
        if (s == null || s.isEmpty()) return null;
        try {
            return AnnonceStatus.valueOf(s);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
