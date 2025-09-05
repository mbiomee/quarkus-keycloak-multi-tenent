package org.example;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/controller1")
public class Controller1 {
    @GET
    @Produces(MediaType.TEXT_PLAIN)
    @RolesAllowed("user") // role from realm-1
    public String hello() {
        return "Hello from Controller1 (realm-1) - Authenticated!";
    }
}
