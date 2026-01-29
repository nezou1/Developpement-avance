package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.dao;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.model.Annonce;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion CRUD des annonces.
 */
public class AnnonceDAO extends DAO<Annonce> {

    @Override
    public Annonce create(Annonce obj) throws Exception {
        String sql = "INSERT INTO annonce (title, description, adress, mail, date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, obj.getTitle());
            ps.setString(2, obj.getDescription());
            ps.setString(3, obj.getAdress());
            ps.setString(4, obj.getMail());
            ps.setObject(5, obj.getDate() != null ? obj.getDate() : LocalDateTime.now());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    obj.setId(rs.getInt(1));
                }
            }
        }
        return obj;
    }

    @Override
    public Annonce find(int id) throws Exception {
        String sql = "SELECT id, title, description, adress, mail, date FROM annonce WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Annonce> list() throws Exception {
        List<Annonce> list = new ArrayList<>();
        String sql = "SELECT id, title, description, adress, mail, date FROM annonce ORDER BY date DESC";
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public Annonce update(Annonce obj) throws Exception {
        String sql = "UPDATE annonce SET title = ?, description = ?, adress = ?, mail = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, obj.getTitle());
            ps.setString(2, obj.getDescription());
            ps.setString(3, obj.getAdress());
            ps.setString(4, obj.getMail());
            ps.setInt(5, obj.getId());
            ps.executeUpdate();
        }
        return obj;
    }

    @Override
    public void delete(int id) throws Exception {
        String sql = "DELETE FROM annonce WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Annonce mapRow(ResultSet rs) throws SQLException {
        Annonce a = new Annonce();
        a.setId(rs.getInt("id"));
        a.setTitle(rs.getString("title"));
        a.setDescription(rs.getString("description"));
        a.setAdress(rs.getString("adress"));
        a.setMail(rs.getString("mail"));
        Timestamp ts = rs.getTimestamp("date");
        a.setDate(ts != null ? ts.toLocalDateTime() : null);
        return a;
    }
}
