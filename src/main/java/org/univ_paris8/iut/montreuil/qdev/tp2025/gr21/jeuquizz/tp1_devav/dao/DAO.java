package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.dao;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.db.ConnectionDB;

import java.sql.Connection;
import java.util.List;

/**
 * DAO abstrait définissant les méthodes CRUD à implémenter.
 */
public abstract class DAO<T> {

    protected Connection getConnection() throws Exception {
        return ConnectionDB.getInstance();
    }

    public abstract T create(T obj) throws Exception;

    public abstract T find(int id) throws Exception;

    public abstract List<T> list() throws Exception;

    public abstract T update(T obj) throws Exception;

    public abstract void delete(int id) throws Exception;
}
