# Quarkus Keycloak Multi-Tenant POC

## Overview
This project demonstrates a **Quarkus microservice with multi-tenant Keycloak authentication**, featuring two REST controllers secured by different Keycloak realms.

## Architecture

### Components
- **Quarkus 3.8.2**: Main microservice framework
- **Keycloak 26.0.0**: OIDC authentication provider (Dockerized)
- **Oracle XE**: Database backend for Keycloak (Dockerized)
- **Multi-tenant OIDC**: Dynamic tenant resolution based on request path

### Security Model
- **Controller1** (`/controller1`): Protected by `realm-1`, requires `user` role
- **Controller2** (`/controller2`): Protected by `realm-2`, requires `admin` role
- **PathTenantResolver**: Custom logic to select tenant based on request path

## Project Structure

```
quarkus-keycloak-multi-tenent/
├── src/main/java/org/example/
│   ├── Controller1.java           # Secured by realm-1
│   ├── Controller2.java           # Secured by realm-2
│   └── PathTenantResolver.java    # Multi-tenant logic
├── src/main/resources/
│   └── application.properties     # OIDC configuration
├── docker-compose.yml             # Keycloak + Oracle infrastructure
├── setup-keycloak.sh             # Automated Keycloak setup
├── test-poc.sh                   # Testing script
└── README.md                     # This file
```

## Quick Start

### 1. Start Infrastructure
```bash
docker compose up -d
```

### 2. Setup Keycloak Realms and Clients
```bash
./setup-keycloak.sh
```

### 3. Create Users (via Keycloak Admin Console)
1. Open http://localhost:8080/admin (admin/admin)
2. Create users in both realms:
   - **realm-1**: Create user with `user` role
   - **realm-2**: Create user with `admin` role

### 4. Start Quarkus Application
```bash
mvn quarkus:dev
```

### 5. Test the Application
```bash
./test-poc.sh
```

## Configuration Details

### Application Properties
```properties
# Multi-tenant OIDC configuration
quarkus.oidc.tenant-enabled=true

# Realm-1 configuration
quarkus.oidc.realm1.auth-server-url=http://localhost:8080/realms/realm-1
quarkus.oidc.realm1.client-id=client1
quarkus.oidc.realm1.credentials.secret=<generated-secret>

# Realm-2 configuration  
quarkus.oidc.realm2.auth-server-url=http://localhost:8080/realms/realm-2
quarkus.oidc.realm2.client-id=client2
quarkus.oidc.realm2.credentials.secret=<generated-secret>
```

### Client Secrets
Client secrets are automatically generated during setup. Check the output of `setup-keycloak.sh` or retrieve them via:
```bash
# Get client1 secret from realm-1
curl -H "Authorization: Bearer <admin-token>" \
  http://localhost:8080/admin/realms/realm-1/clients/<client1-id>/client-secret

# Get client2 secret from realm-2  
curl -H "Authorization: Bearer <admin-token>" \
  http://localhost:8080/admin/realms/realm-2/clients/<client2-id>/client-secret
```

## Testing Authentication Flow

### Browser Testing (Recommended)
1. **Test Controller1**: http://localhost:8081/controller1
   - Should redirect to realm-1 login
   - Login with realm-1 user (must have `user` role)
   - Should return: "Hello from Controller1 (realm-1) - Authenticated!"

2. **Test Controller2**: http://localhost:8081/controller2
   - Should redirect to realm-2 login  
   - Login with realm-2 user (must have `admin` role)
   - Should return: "Hello from Controller2 (realm-2) - Authenticated!"

### API Testing
```bash
# Test with curl (will show redirect to Keycloak)
curl -v http://localhost:8081/controller1
curl -v http://localhost:8081/controller2

# Test with proper authentication headers
curl -H "Authorization: Bearer <access-token>" http://localhost:8081/controller1
```

## Key Implementation Details

### PathTenantResolver
```java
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
        return "realm1"; // default
    }
}
```

### Controller Security
```java
@Path("/controller1")
public class Controller1 {
    @GET
    @RolesAllowed("user") // realm-1 role
    public String hello() {
        return "Hello from Controller1 (realm-1) - Authenticated!";
    }
}
```

## Troubleshooting

### Common Issues

1. **OIDC Timeout Errors**: 
   - Ensure Keycloak is running: `docker compose ps`
   - Check realm URLs are accessible: `curl http://localhost:8080/realms/realm-1/.well-known/openid-configuration`

2. **Authentication Not Required**:
   - Verify security annotations are present: `@RolesAllowed`
   - Check OIDC is enabled: `quarkus.oidc.enabled` should not be `false`
   - Ensure correct client secrets in application.properties

3. **Wrong Tenant Selected**:
   - Verify PathTenantResolver logic
   - Check application logs for tenant resolution

4. **Role Access Denied**:
   - Verify user has correct roles in Keycloak
   - Check role mapping in Keycloak client configuration

### Debug Mode
Start with additional logging:
```bash
mvn quarkus:dev -Dquarkus.log.category."io.quarkus.oidc".level=DEBUG
```

## Production Considerations

1. **Security**:
   - Use proper secrets management (not hardcoded)
   - Enable HTTPS in production
   - Configure proper CORS settings

2. **Performance**:
   - Enable OIDC token caching
   - Use connection pooling for database
   - Consider Keycloak clustering

3. **Monitoring**:
   - Add health checks
   - Implement metrics collection
   - Set up logging aggregation

## Docker Compose Services

- **Keycloak**: Port 8080, admin console at /admin
- **Oracle DB**: Port 1521, used as Keycloak backend
- **Quarkus App**: Port 8081, REST endpoints

## Useful Commands

```bash
# View logs
docker compose logs keycloak
docker compose logs oracle-db

# Restart services
docker compose restart keycloak
docker compose restart oracle-db

# Clean restart
docker compose down && docker compose up -d

# Check application health
curl http://localhost:8081/q/health
```

## Next Steps for Production

1. **Configure Production Database**: Replace Oracle XE with production Oracle instance
2. **SSL/TLS Setup**: Enable HTTPS for all components  
3. **High Availability**: Set up Keycloak clustering
4. **Monitoring**: Add Prometheus metrics and health checks
5. **CI/CD**: Create deployment pipelines
6. **Security Hardening**: Review and harden all configurations
