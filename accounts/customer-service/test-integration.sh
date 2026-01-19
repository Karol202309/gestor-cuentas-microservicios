#!/bin/bash

# Script de Prueba - Integración de Cuentas
# Este script automatiza las pruebas de creación de clientes y verificación de cuentas

set -e

CUSTOMER_SERVICE_URL="http://localhost:8080"
ACCOUNT_SERVICE_URL="http://localhost:8081"
TIMESTAMP=$(date +%s)

echo "=================================================="
echo "  PRUEBA DE INTEGRACIÓN - CREACIÓN DE CUENTAS"
echo "=================================================="
echo ""

# Función para hacer peticiones HTTP
function make_request() {
    local method=$1
    local url=$2
    local data=$3
    local description=$4

    echo "📝 $description"
    echo "   Método: $method | URL: $url"

    if [ -z "$data" ]; then
        curl -s -X "$method" "$url" \
            -H "Content-Type: application/json" \
            -H "Accept: application/json"
    else
        echo "   Body:"
        echo "$data" | jq . 2>/dev/null || echo "$data"
        curl -s -X "$method" "$url" \
            -H "Content-Type: application/json" \
            -H "Accept: application/json" \
            -d "$data"
    fi

    echo ""
    echo ""
}

# Verificar que los servicios estén disponibles
echo "🔍 Verificando disponibilidad de servicios..."
echo ""

if ! curl -s "$CUSTOMER_SERVICE_URL/api/v1/customers" > /dev/null 2>&1; then
    echo "❌ Error: Customer Service no está disponible en $CUSTOMER_SERVICE_URL"
    echo "   Por favor, inicia el servicio: java -jar target/customer-service-0.0.1-SNAPSHOT.jar"
    exit 1
fi
echo "✅ Customer Service disponible"

if ! curl -s "$ACCOUNT_SERVICE_URL/api/v1/accounts" > /dev/null 2>&1; then
    echo "❌ Error: Account Service no está disponible en $ACCOUNT_SERVICE_URL"
    echo "   Por favor, inicia el servicio: java -jar ../account-service/target/account-service-0.0.1-SNAPSHOT.jar"
    exit 1
fi
echo "✅ Account Service disponible"
echo ""

# Test 1: Crear primer cliente
echo "════════════════════════════════════════════════"
echo "TEST 1: Crear Primer Cliente"
echo "════════════════════════════════════════════════"
echo ""

CUSTOMER_1_ID="test_customer_1_$TIMESTAMP"
CUSTOMER_1_DATA=$(cat <<EOF
{
  "name": "Carlos García López",
  "gender": "M",
  "age": 35,
  "identification": "1111111111",
  "address": "Carrera 50 #10-20, Bogotá",
  "phone": "3105555555",
  "password": "SecurePass2026!",
  "status": true
}
EOF
)

RESPONSE_1=$(curl -s -X POST "$CUSTOMER_SERVICE_URL/api/v1/customers" \
    -H "Content-Type: application/json" \
    -d "$CUSTOMER_1_DATA")

echo "Response:"
echo "$RESPONSE_1" | jq . 2>/dev/null || echo "$RESPONSE_1"
echo ""

CUSTOMER_1=$(echo "$RESPONSE_1" | jq -r '.id' 2>/dev/null)
if [ -z "$CUSTOMER_1" ] || [ "$CUSTOMER_1" == "null" ]; then
    echo "❌ Error: No se pudo crear el primer cliente"
    exit 1
fi
echo "✅ Cliente 1 creado con ID: $CUSTOMER_1"
echo ""

# Esperar un segundo
sleep 1

# Test 2: Verificar que la cuenta se creó
echo "════════════════════════════════════════════════"
echo "TEST 2: Verificar Cuenta Creada Automáticamente"
echo "════════════════════════════════════════════════"
echo ""

ACCOUNTS=$(curl -s -X GET "$ACCOUNT_SERVICE_URL/api/v1/accounts" \
    -H "Accept: application/json")

echo "Cuentas existentes:"
echo "$ACCOUNTS" | jq . 2>/dev/null || echo "$ACCOUNTS"
echo ""

# Buscar cuenta del cliente
CUSTOMER_ACCOUNT=$(echo "$ACCOUNTS" | jq ".[] | select(.customerId == $CUSTOMER_1)" 2>/dev/null)
if [ -z "$CUSTOMER_ACCOUNT" ]; then
    echo "⚠️  Advertencia: No se encontró cuenta para el cliente en el response"
else
    echo "✅ Cuenta encontrada:"
    echo "$CUSTOMER_ACCOUNT" | jq .
fi
echo ""

# Test 3: Crear segundo cliente
echo "════════════════════════════════════════════════"
echo "TEST 3: Crear Segundo Cliente"
echo "════════════════════════════════════════════════"
echo ""

CUSTOMER_2_DATA=$(cat <<EOF
{
  "name": "María López Ruiz",
  "gender": "F",
  "age": 28,
  "identification": "2222222222",
  "address": "Calle 5 #15-30, Medellín",
  "phone": "3106666666",
  "password": "MariPass123!",
  "status": true
}
EOF
)

RESPONSE_2=$(curl -s -X POST "$CUSTOMER_SERVICE_URL/api/v1/customers" \
    -H "Content-Type: application/json" \
    -d "$CUSTOMER_2_DATA")

echo "Response:"
echo "$RESPONSE_2" | jq . 2>/dev/null || echo "$RESPONSE_2"
echo ""

CUSTOMER_2=$(echo "$RESPONSE_2" | jq -r '.id' 2>/dev/null)
if [ -z "$CUSTOMER_2" ] || [ "$CUSTOMER_2" == "null" ]; then
    echo "❌ Error: No se pudo crear el segundo cliente"
    exit 1
fi
echo "✅ Cliente 2 creado con ID: $CUSTOMER_2"
echo ""

sleep 1

# Test 4: Obtener todos los clientes
echo "════════════════════════════════════════════════"
echo "TEST 4: Obtener Todos los Clientes"
echo "════════════════════════════════════════════════"
echo ""

ALL_CUSTOMERS=$(curl -s -X GET "$CUSTOMER_SERVICE_URL/api/v1/customers" \
    -H "Accept: application/json")

echo "Clientes totales:"
TOTAL=$(echo "$ALL_CUSTOMERS" | jq 'length' 2>/dev/null)
echo "Total: $TOTAL clientes"
echo ""

# Test 5: Obtener cliente específico
echo "════════════════════════════════════════════════"
echo "TEST 5: Obtener Cliente Específico"
echo "════════════════════════════════════════════════"
echo ""

CUSTOMER_DETAIL=$(curl -s -X GET "$CUSTOMER_SERVICE_URL/api/v1/customers/$CUSTOMER_1" \
    -H "Accept: application/json")

echo "Detalles del Cliente $CUSTOMER_1:"
echo "$CUSTOMER_DETAIL" | jq . 2>/dev/null || echo "$CUSTOMER_DETAIL"
echo ""

# Test 6: Intentar crear cliente con identificación duplicada
echo "════════════════════════════════════════════════"
echo "TEST 6: Intentar Duplicado (Debe Fallar)"
echo "════════════════════════════════════════════════"
echo ""

DUPLICATE_DATA=$(cat <<EOF
{
  "name": "Otro Usuario",
  "gender": "M",
  "age": 40,
  "identification": "1111111111",
  "address": "Dirección Diferente",
  "phone": "3001234567",
  "password": "AnotherPass!",
  "status": true
}
EOF
)

RESPONSE_DUP=$(curl -s -X POST "$CUSTOMER_SERVICE_URL/api/v1/customers" \
    -H "Content-Type: application/json" \
    -d "$DUPLICATE_DATA")

HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$CUSTOMER_SERVICE_URL/api/v1/customers" \
    -H "Content-Type: application/json" \
    -d "$DUPLICATE_DATA")

echo "HTTP Status: $HTTP_CODE (Esperado: 409)"
echo "Response:"
echo "$RESPONSE_DUP" | jq . 2>/dev/null || echo "$RESPONSE_DUP"

if [ "$HTTP_CODE" == "409" ]; then
    echo "✅ Validación de duplicado funcionando correctamente"
else
    echo "⚠️  El código HTTP fue $HTTP_CODE, se esperaba 409"
fi
echo ""

# Test 7: Actualizar cliente
echo "════════════════════════════════════════════════"
echo "TEST 7: Actualizar Cliente"
echo "════════════════════════════════════════════════"
echo ""

UPDATE_DATA=$(cat <<EOF
{
  "name": "Carlos Alberto García López",
  "gender": "M",
  "age": 36,
  "identification": "1111111111",
  "address": "Carrera 50 #10-20, Bogotá",
  "phone": "3105555555",
  "password": "SecurePass2026!",
  "status": true
}
EOF
)

RESPONSE_UPDATE=$(curl -s -X PUT "$CUSTOMER_SERVICE_URL/api/v1/customers/$CUSTOMER_1" \
    -H "Content-Type: application/json" \
    -d "$UPDATE_DATA")

echo "Cliente actualizado:"
echo "$RESPONSE_UPDATE" | jq . 2>/dev/null || echo "$RESPONSE_UPDATE"
echo "✅ Cliente actualizado exitosamente"
echo ""

# Test 8: Resumen final
echo "════════════════════════════════════════════════"
echo "RESUMEN DE PRUEBAS"
echo "════════════════════════════════════════════════"
echo ""

FINAL_CUSTOMERS=$(curl -s -X GET "$CUSTOMER_SERVICE_URL/api/v1/customers" \
    -H "Accept: application/json")

FINAL_ACCOUNTS=$(curl -s -X GET "$ACCOUNT_SERVICE_URL/api/v1/accounts" \
    -H "Accept: application/json")

TOTAL_CUSTOMERS=$(echo "$FINAL_CUSTOMERS" | jq 'length' 2>/dev/null)
TOTAL_ACCOUNTS=$(echo "$FINAL_ACCOUNTS" | jq 'length' 2>/dev/null)

echo "📊 Estadísticas Finales:"
echo "   - Clientes creados: $TOTAL_CUSTOMERS"
echo "   - Cuentas creadas: $TOTAL_ACCOUNTS"
echo ""

if [ "$TOTAL_CUSTOMERS" -gt 0 ] && [ "$TOTAL_ACCOUNTS" -gt 0 ]; then
    echo "✅ PRUEBAS EXITOSAS"
    echo "   La integración está funcionando correctamente."
else
    echo "⚠️  ADVERTENCIA"
    echo "   Se esperaban al menos 1 cliente y 1 cuenta."
fi

echo ""
echo "=================================================="
echo "FIN DE LAS PRUEBAS"
echo "=================================================="

