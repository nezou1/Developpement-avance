package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.api;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Exercice 1 – Endpoint simple /api/params : QueryParams et PathParams.
 */
@Path("params")
@Produces(MediaType.APPLICATION_JSON)
public class ParamsResource {

    /**
     * Exemple : GET /api/params?name=foo&age=25
     */
    @GET
    public Response params(
            @QueryParam("name") String name,
            @QueryParam("age") Integer age) {
        ParamsResponse body = new ParamsResponse();
        body.setQueryName(name);
        body.setQueryAge(age);
        return Response.ok(body).build();
    }

    /**
     * Exemple : GET /api/params/123
     */
    @GET
    @Path("{id}")
    public Response paramById(@PathParam("id") Long id) {
        ParamsResponse body = new ParamsResponse();
        body.setPathId(id);
        return Response.ok(body).build();
    }

    public static class ParamsResponse {
        private String queryName;
        private Integer queryAge;
        private Long pathId;

        public String getQueryName() {
            return queryName;
        }

        public void setQueryName(String queryName) {
            this.queryName = queryName;
        }

        public Integer getQueryAge() {
            return queryAge;
        }

        public void setQueryAge(Integer queryAge) {
            this.queryAge = queryAge;
        }

        public Long getPathId() {
            return pathId;
        }

        public void setPathId(Long pathId) {
            this.pathId = pathId;
        }
    }
}
