#!/bin/bash

# Script para iniciar el Accounts Microservice con Swagger
# Uso: ./start-service.sh [opción]
#      opción: maven | docker | docker-compose

set -e

# Colores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Función para imprimir con color
print_header() {
    echo -e "${BLUE}========================================${NC}"
    echo -e "${BLUE}$1${NC}"
    echo -e "${BLUE}========================================${NC}"
}

print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠️  $1${NC}"
}

print_info() {
    echo -e "${BLUE}ℹ️  $1${NC}"
}

# Función para mostrar opciones
show_help() {
    echo ""
    echo "Uso: $0 [opción]"
    echo ""
    echo "Opciones disponibles:"
    echo "  maven            - Ejecutar con Maven (mvn spring-boot:run)"
    echo "  docker           - Ejecutar con Docker (construir imagen y ejecutar)"
    echo "  docker-compose   - Ejecutar con Docker Compose"
    echo "  help             - Mostrar esta ayuda"
    echo ""
    echo "Ejemplo:"
    echo "  $0 maven"
    echo "  $0 docker"
    echo "  $0 docker-compose"
    echo ""
}

# Obtener opción
OPTION=${1:-maven}

print_header "Accounts Microservice Launcher"
print_success "Iniciando con opción: $OPTION"
print_info "Swagger UI estará disponible en: http://localhost:8081/swagger-ui.html"
echo ""

case "$OPTION" in
    maven)
        print_info "Compilando e iniciando con Maven..."
        mvn clean compile
        print_success "Compilación completada"
        echo ""
        print_warning "Iniciando aplicación (Ctrl+C para detener)..."
        mvn spring-boot:run
        ;;
    docker)
        print_info "Construyendo imagen Docker..."
        mvn clean package
        docker build -t accounts-service .
        print_success "Imagen construida"
        echo ""
        print_warning "Iniciando contenedor (Ctrl+C para detener)..."
        docker run -p 8081:8081 --name accounts-service accounts-service
        ;;
    docker-compose)
        print_info "Iniciando con Docker Compose..."
        docker-compose up --build
        ;;
    help|-h|--help)
        show_help
        exit 0
        ;;
    *)
        echo -e "${RED}❌ Opción no reconocida: $OPTION${NC}"
        show_help
        exit 1
        ;;
esac

