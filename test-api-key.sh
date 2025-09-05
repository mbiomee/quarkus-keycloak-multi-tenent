#!/bin/bash

echo "🧪 Testing API Key Authentication for Controller2"
echo "=================================================="

# Test 1: Access without API key (should return 401)
echo "Test 1: Access without API key"
curl -s -o /dev/null -w "Status: %{http_code}\n" http://localhost:8081/controller2
echo

# Test 2: Access with valid API key in header
echo "Test 2: Access with valid API key (X-API-Key header)"
curl -H "X-API-Key: test-api-key-123" http://localhost:8081/controller2
echo

# Test 3: Access with valid API key in Authorization header
echo "Test 3: Access with valid API key (Authorization header)"
curl -H "Authorization: ApiKey test-api-key-123" http://localhost:8081/controller2
echo

# Test 4: Access admin endpoint with admin API key
echo "Test 4: Access admin endpoint with admin API key"
curl -H "X-API-Key: admin-api-key-456" http://localhost:8081/controller2/admin
echo

# Test 5: Access public endpoint (no auth required)
echo "Test 5: Access public endpoint (no auth required)"
curl http://localhost:8081/controller2/public
echo

# Test 6: Access with invalid API key
echo "Test 6: Access with invalid API key"
curl -s -o /dev/null -w "Status: %{http_code}\n" -H "X-API-Key: invalid-key" http://localhost:8081/controller2
echo

# Test 7: Verify Controller1 still works with OIDC (should require token)
echo "Test 7: Controller1 still requires OIDC token"
curl -s -o /dev/null -w "Status: %{http_code}\n" http://localhost:8081/controller1
echo

echo "=================================================="
echo "✅ API Key authentication testing complete!"
echo ""
echo "Available API Keys:"
echo "  - test-api-key-123 (api-user role)"
echo "  - admin-api-key-456 (admin role)"
echo "  - service-api-key-789 (service role)"
echo ""
echo "Usage examples:"
echo "  curl -H 'X-API-Key: test-api-key-123' http://localhost:8081/controller2"
echo "  curl -H 'Authorization: ApiKey admin-api-key-456' http://localhost:8081/controller2/admin"
