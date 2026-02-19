package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api;

import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.auth.AuthFilter;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.exception.ConflictExceptionMapper;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.exception.GenericExceptionMapper;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.exception.NotFoundExceptionMapper;
import org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.exception.ValidationExceptionMapper;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

import java.util.Set;

/**
 * Point d'entrée JAX-RS : base path /api.
 * Configuration explicite des classes de ressource et des mappers d'erreur.
 */
@ApplicationPath("api")
public class JaxRsApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        return Set.of(
                HelloWorldResource.class,
                ParamsResource.class,
                AnnonceResource.class,
                LoginResource.class,
                AuthFilter.class,
                ValidationExceptionMapper.class,
                NotFoundExceptionMapper.class,
                ConflictExceptionMapper.class,
                GenericExceptionMapper.class
        );
    }
}
