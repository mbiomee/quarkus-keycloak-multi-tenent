# API Key Authentication Implementation

This branch implements **API Key authentication** for Controller2 while keeping **OIDC authentication** for Controller1.

## 🏗️ Architecture

- **Controller1**: Uses OIDC with Keycloak realm-1
- **Controller2**: Uses API Key authentication
- **Hybrid Security**: Both authentication mechanisms coexist

## 🔑 API Key Configuration

### Predefined API Keys

| API Key | User | Role | Access |
|---------|------|------|--------|
| `test-api-key-123` | api-user | api-user | Basic access |
| `admin-api-key-456` | admin | admin | Admin access |
| `service-api-key-789` | service | service | Service access |

### Authentication Methods

1. **X-API-Key Header**:
   ```bash
   curl -H "X-API-Key: test-api-key-123" http://localhost:8081/controller2
   ```

2. **Authorization Header**:
   ```bash
   curl -H "Authorization: ApiKey test-api-key-123" http://localhost:8081/controller2
   ```

## 🎯 Endpoints

### Controller2 (API Key Auth)

- `GET /controller2` - Requires `api-user` role
- `GET /controller2/admin` - Requires `admin` role  
- `GET /controller2/public` - No authentication required

### Controller1 (OIDC Auth)

- `GET /controller1` - Requires OIDC token from realm-1

## 🧪 Testing

### Manual Testing
```bash
chmod +x test-api-key.sh
./test-api-key.sh
```

### Postman Testing
Import `Quarkus-API-Key-Testing.postman_collection.json`

## 🔧 Implementation Details

### Components Created

1. **ApiKeyAuthenticationMechanism**: Custom HTTP authentication mechanism
2. **ApiKeyService**: Manages API key validation and user mapping
3. **Updated PathTenantResolver**: Only handles Controller1 for OIDC
4. **Updated Controller2**: Uses role-based access with API keys

### Security Configuration

- Controller2 paths use custom API key authentication
- Controller1 paths continue using OIDC with Keycloak
- Public endpoints bypass authentication
- Role-based access control maintained

## 🚀 Benefits

- **Flexibility**: Different auth methods for different use cases
- **Performance**: API key auth is faster than OIDC for service-to-service
- **Compatibility**: Maintains existing OIDC setup for user authentication
- **Scalability**: Easy to add more API keys or authentication methods

## 🔄 Switching Back

To return to OIDC-only authentication:
```bash
git checkout main
```

## 🎯 Use Cases

This hybrid approach is ideal for:
- **User-facing APIs** (Controller1) → OIDC authentication
- **Service-to-service APIs** (Controller2) → API key authentication
- **Public APIs** → No authentication required
- **Admin APIs** → Role-based access control

## 📋 Quick Start

1. **Start the application**:
   ```bash
   mvn quarkus:dev
   ```

2. **Test API key endpoints**:
   ```bash
   ./test-api-key.sh
   ```

3. **Import Postman collection**:
   - Import `Quarkus-API-Key-Testing.postman_collection.json`
   - Set `base_url` variable to `http://localhost:8081`

## 🔐 Security Notes

- API keys are stored in memory for this POC
- In production, store API keys in a secure database
- Consider API key rotation and expiration
- Monitor API key usage and implement rate limiting
- Use HTTPS in production environments
