package org.example;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class ApiKeyService {

    // In production, store these in a database or external service
    private final Map<String, ApiKeyInfo> apiKeys = new ConcurrentHashMap<>();

    public ApiKeyService() {
        // Initialize with some test API keys
        apiKeys.put("test-api-key-123", new ApiKeyInfo("api-user", "api-user"));
        apiKeys.put("admin-api-key-456", new ApiKeyInfo("admin", "admin"));
        apiKeys.put("service-api-key-789", new ApiKeyInfo("service", "service"));
    }

    public Uni<Boolean> validateApiKey(String apiKey) {
        return Uni.createFrom().item(() -> apiKeys.containsKey(apiKey));
    }

    public String getUserForApiKey(String apiKey) {
        ApiKeyInfo info = apiKeys.get(apiKey);
        return info != null ? info.user : null;
    }

    public String getRoleForApiKey(String apiKey) {
        ApiKeyInfo info = apiKeys.get(apiKey);
        return info != null ? info.role : null;
    }

    // Method to add new API keys (for testing/admin purposes)
    public void addApiKey(String apiKey, String user, String role) {
        apiKeys.put(apiKey, new ApiKeyInfo(user, role));
    }

    // Method to revoke API keys
    public void revokeApiKey(String apiKey) {
        apiKeys.remove(apiKey);
    }

    private static class ApiKeyInfo {
        final String user;
        final String role;

        ApiKeyInfo(String user, String role) {
            this.user = user;
            this.role = role;
        }
    }
}
