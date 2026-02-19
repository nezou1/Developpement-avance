package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api.dto;

import java.util.List;

/**
 * Réponse JSON normalisée en cas d'erreur (Exercices 3 et 4).
 */
public class ErrorResponseDto {
    private int code;
    private String message;
    private List<String> errors;

    public ErrorResponseDto(int code, String message) {
        this.code = code;
        this.message = message;
        this.errors = null;
    }

    public ErrorResponseDto(int code, String message, List<String> errors) {
        this.code = code;
        this.message = message;
        this.errors = errors;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<String> getErrors() {
        return errors;
    }

    public void setErrors(List<String> errors) {
        this.errors = errors;
    }
}
