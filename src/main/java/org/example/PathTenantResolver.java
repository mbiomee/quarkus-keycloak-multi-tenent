package org.example;

import io.quarkus.oidc.TenantResolver;
import io.vertx.ext.web.RoutingContext;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PathTenantResolver implements TenantResolver {

    @Override
    public String resolve(RoutingContext context) {
        String path = context.request().path();
        if (path.startsWith("/controller1")) {
            return "realm1";
        } else if (path.startsWith("/controller2")) {
            return "realm2";
        }
        return null;
    }
}
