package org.example;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/controller2")
public class Controller2 {
    
    @GET
    @RolesAllowed("api-user")
    @Produces(MediaType.TEXT_PLAIN)
    public String hello() {
        return "Hello from Controller2 (API Key Authentication)";
    }

    @GET
    @Path("/admin")
    @RolesAllowed("admin")
    @Produces(MediaType.TEXT_PLAIN)
    public String admin() {
        return "Admin endpoint from Controller2 (API Key Authentication)";
    }

    @GET
    @Path("/public")
    @Produces(MediaType.TEXT_PLAIN)
    public String publicEndpoint() {
        return "Public endpoint from Controller2 (No Authentication Required)";
    }
}
