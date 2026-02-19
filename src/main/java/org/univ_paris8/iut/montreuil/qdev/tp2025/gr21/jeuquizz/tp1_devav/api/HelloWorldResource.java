package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Exercice 1 – Endpoint simple /api/helloWorld
 */
@Path("helloWorld")
@Produces(MediaType.APPLICATION_JSON)
public class HelloWorldResource {

    @GET
    public Response helloWorld() {
        return Response.ok().entity(new HelloResponse("Hello World")).build();
    }

    public static class HelloResponse {
        private String message;

        public HelloResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}
