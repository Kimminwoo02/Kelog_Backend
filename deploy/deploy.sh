#!/bin/bash
set -e

# ===========================================
# Kelog Backend Deployment Script
# ===========================================

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Configuration
DEPLOY_DIR="/opt/kelog"
COMPOSE_FILE="docker-compose.prod.yml"
BACKUP_DIR="/opt/kelog/backups"

# Functions
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if running as root or with sudo
check_permissions() {
    if [ "$EUID" -ne 0 ]; then
        log_error "Please run as root or with sudo"
        exit 1
    fi
}

# Load environment variables
load_env() {
    local env_file="${1:-.env.prod}"
    if [ -f "$DEPLOY_DIR/$env_file" ]; then
        log_info "Loading environment from $env_file"
        export $(grep -v '^#' "$DEPLOY_DIR/$env_file" | xargs)
    else
        log_error "Environment file not found: $env_file"
        exit 1
    fi
}

# Backup database
backup_database() {
    log_info "Creating database backup..."
    mkdir -p "$BACKUP_DIR"

    local backup_file="$BACKUP_DIR/kelog_$(date +%Y%m%d_%H%M%S).sql"

    docker exec kelog-mysql mysqldump -u root -p"$MYSQL_ROOT_PASSWORD" "$MYSQL_DATABASE" > "$backup_file" 2>/dev/null || {
        log_warn "Database backup failed or container not running"
        return 0
    }

    # Keep only last 7 backups
    ls -t "$BACKUP_DIR"/*.sql 2>/dev/null | tail -n +8 | xargs -r rm

    log_info "Backup created: $backup_file"
}

# Pull latest images
pull_images() {
    log_info "Pulling latest Docker images..."
    cd "$DEPLOY_DIR"
    docker-compose -f "$COMPOSE_FILE" pull
}

# Deploy application
deploy() {
    log_info "Deploying application..."
    cd "$DEPLOY_DIR"

    # Stop existing containers
    docker-compose -f "$COMPOSE_FILE" down --remove-orphans || true

    # Start new containers
    docker-compose -f "$COMPOSE_FILE" up -d

    log_info "Waiting for services to be healthy..."
    sleep 15
}

# Health check
health_check() {
    log_info "Running health check..."

    local max_attempts=30
    local attempt=1

    while [ $attempt -le $max_attempts ]; do
        if curl -sf http://localhost:8080/api/actuator/health > /dev/null 2>&1; then
            log_info "Health check passed!"
            return 0
        fi

        log_warn "Attempt $attempt/$max_attempts - Service not ready yet..."
        sleep 2
        ((attempt++))
    done

    log_error "Health check failed after $max_attempts attempts"
    return 1
}

# Cleanup old images
cleanup() {
    log_info "Cleaning up old Docker images..."
    docker image prune -f
    docker volume prune -f
}

# Rollback to previous version
rollback() {
    log_error "Deployment failed! Rolling back..."
    cd "$DEPLOY_DIR"

    # Get previous image tag from backup
    if [ -f "$DEPLOY_DIR/.previous_tag" ]; then
        local previous_tag=$(cat "$DEPLOY_DIR/.previous_tag")
        export IMAGE_TAG="$previous_tag"
        docker-compose -f "$COMPOSE_FILE" up -d
        log_info "Rolled back to version: $previous_tag"
    else
        log_error "No previous version found for rollback"
        exit 1
    fi
}

# Show logs
show_logs() {
    cd "$DEPLOY_DIR"
    docker-compose -f "$COMPOSE_FILE" logs -f --tail=100
}

# Show status
show_status() {
    cd "$DEPLOY_DIR"
    echo ""
    log_info "=== Container Status ==="
    docker-compose -f "$COMPOSE_FILE" ps
    echo ""
    log_info "=== Resource Usage ==="
    docker stats --no-stream --format "table {{.Name}}\t{{.CPUPerc}}\t{{.MemUsage}}" $(docker-compose -f "$COMPOSE_FILE" ps -q)
}

# Main deployment flow
main() {
    local command="${1:-deploy}"
    local env_file="${2:-.env.prod}"

    case "$command" in
        deploy)
            check_permissions
            load_env "$env_file"

            # Save current tag for rollback
            echo "${IMAGE_TAG:-latest}" > "$DEPLOY_DIR/.previous_tag.bak"

            backup_database
            pull_images
            deploy

            if health_check; then
                mv "$DEPLOY_DIR/.previous_tag.bak" "$DEPLOY_DIR/.previous_tag"
                cleanup
                log_info "Deployment completed successfully!"
                show_status
            else
                rollback
                exit 1
            fi
            ;;
        rollback)
            check_permissions
            load_env "$env_file"
            rollback
            ;;
        status)
            load_env "$env_file"
            show_status
            ;;
        logs)
            load_env "$env_file"
            show_logs
            ;;
        backup)
            check_permissions
            load_env "$env_file"
            backup_database
            ;;
        restart)
            check_permissions
            load_env "$env_file"
            cd "$DEPLOY_DIR"
            docker-compose -f "$COMPOSE_FILE" restart
            health_check
            ;;
        stop)
            check_permissions
            load_env "$env_file"
            cd "$DEPLOY_DIR"
            docker-compose -f "$COMPOSE_FILE" down
            ;;
        *)
            echo "Usage: $0 {deploy|rollback|status|logs|backup|restart|stop} [env_file]"
            echo ""
            echo "Commands:"
            echo "  deploy   - Deploy the application (default)"
            echo "  rollback - Rollback to previous version"
            echo "  status   - Show container status"
            echo "  logs     - Show container logs"
            echo "  backup   - Create database backup"
            echo "  restart  - Restart all containers"
            echo "  stop     - Stop all containers"
            exit 1
            ;;
    esac
}

main "$@"
