package org.example;

import io.quarkus.oidc.TenantResolver;
import io.vertx.ext.web.RoutingContext;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PathTenantResolver implements TenantResolver {

    @Override
    public String resolve(RoutingContext context) {
        String path = context.normalizedPath();
        
        // Only handle Controller1 with OIDC - Controller2 uses API key auth
        if (path.startsWith("/controller1")) {
            return "realm1";
        }
        
        // Return null for all other paths (including /controller2)
        return null;
    }
}
