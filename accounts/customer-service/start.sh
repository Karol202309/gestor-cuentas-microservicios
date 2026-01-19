#!/bin/bash

# Script para compilar y ejecutar Customer Service Microservice

set -e

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
cd "$SCRIPT_DIR"

echo "═══════════════════════════════════════════════════════════"
echo "   Customer Service - Build & Run Script"
echo "═══════════════════════════════════════════════════════════"
echo ""

# Kill any existing process on port 8080
echo "🔍 Verificando puerto 8080..."
lsof -i :8080 | grep -v COMMAND | awk '{print $2}' | xargs kill -9 2>/dev/null || true
echo "✅ Puerto 8080 disponible"
echo ""

# Clean and build
echo "🔨 Compilando proyecto..."
mvn clean package -DskipTests -q
echo "✅ Compilación completada"
echo ""

# Check if JAR was created
if [ ! -f "target/customer-service-0.0.1-SNAPSHOT.jar" ]; then
    echo "❌ Error: JAR no fue creado"
    exit 1
fi

echo "═══════════════════════════════════════════════════════════"
echo "   ✅ INICIANDO SERVIDOR"
echo "═══════════════════════════════════════════════════════════"
echo ""
echo "📍 Swagger UI: http://localhost:8080/swagger-ui.html"
echo "📍 OpenAPI JSON: http://localhost:8080/v3/api-docs"
echo ""

# Execute JAR
java -jar target/customer-service-0.0.1-SNAPSHOT.jar

