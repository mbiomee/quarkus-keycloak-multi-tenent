package org.example;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/controller2")
public class Controller2 {
    @GET
    @Produces(MediaType.TEXT_PLAIN)
    @RolesAllowed("admin") // role from realm-2
    public String hello() {
        return "Hello from Controller2 (realm-2) - Authenticated!";
    }
}
