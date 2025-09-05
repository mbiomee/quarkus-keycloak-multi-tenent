package org.example;

import io.quarkus.security.identity.IdentityProviderManager;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.identity.request.AuthenticationRequest;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;
import io.quarkus.vertx.http.runtime.security.ChallengeData;
import io.quarkus.vertx.http.runtime.security.HttpAuthenticationMechanism;
import io.quarkus.vertx.http.runtime.security.HttpCredentialTransport;
import io.smallrye.mutiny.Uni;
import io.vertx.ext.web.RoutingContext;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.Set;

@ApplicationScoped
public class ApiKeyAuthenticationMechanism implements HttpAuthenticationMechanism {

    @Inject
    ApiKeyService apiKeyService;

    @Override
    public Uni<SecurityIdentity> authenticate(RoutingContext context, IdentityProviderManager identityProviderManager) {
        String path = context.normalizedPath();
        
        // Only apply API key auth to controller2 endpoints
        if (!path.startsWith("/controller2")) {
            return Uni.createFrom().nullItem();
        }

        String apiKey = getApiKeyFromRequest(context);
        if (apiKey == null) {
            return Uni.createFrom().nullItem();
        }

        return apiKeyService.validateApiKey(apiKey)
                .onItem().transform(valid -> {
                    if (valid) {
                        String user = apiKeyService.getUserForApiKey(apiKey);
                        String role = apiKeyService.getRoleForApiKey(apiKey);
                        return QuarkusSecurityIdentity.builder()
                                .setPrincipal(() -> user)
                                .addRole(role)
                                .build();
                    }
                    return null;
                });
    }

    @Override
    public Uni<ChallengeData> getChallenge(RoutingContext context) {
        String path = context.normalizedPath();
        if (path.startsWith("/controller2")) {
            return Uni.createFrom().item(new ChallengeData(401, "WWW-Authenticate", "ApiKey"));
        }
        return Uni.createFrom().nullItem();
    }

    @Override
    public Set<Class<? extends AuthenticationRequest>> getCredentialTypes() {
        return Set.of();
    }

    @Override
    public Uni<HttpCredentialTransport> getCredentialTransport(RoutingContext context) {
        return Uni.createFrom().item(new HttpCredentialTransport(HttpCredentialTransport.Type.OTHER_HEADER, "X-API-Key"));
    }

    private String getApiKeyFromRequest(RoutingContext context) {
        // Check X-API-Key header
        String apiKey = context.request().getHeader("X-API-Key");
        if (apiKey != null) {
            return apiKey;
        }
        
        // Check Authorization header with ApiKey scheme
        String authHeader = context.request().getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("ApiKey ")) {
            return authHeader.substring(7);
        }
        
        return null;
    }
}
