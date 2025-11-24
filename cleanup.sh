#!/bin/bash

echo "🧹 Starting Docker cleanup..."
echo ""

# Stop all running containers
echo "🛑 Stopping all running containers..."
docker stop $(docker ps -aq) 2>/dev/null || echo "No running containers to stop"
echo ""

# Remove all containers
echo "🗑️  Removing all containers..."
docker rm $(docker ps -aq) 2>/dev/null || echo "No containers to remove"
echo ""

# Remove all images
echo "🖼️  Removing all images..."
docker rmi $(docker images -q) -f 2>/dev/null || echo "No images to remove"
echo ""

# Remove all volumes
echo "💾 Removing all volumes..."
docker volume rm $(docker volume ls -q) 2>/dev/null || echo "No volumes to remove"
echo ""

# Remove all networks (except default ones)
echo "🌐 Removing all custom networks..."
docker network rm $(docker network ls -q) 2>/dev/null || echo "No custom networks to remove"
echo ""

# Remove all build cache
echo "🧹 Pruning build cache..."
docker builder prune -af
echo ""

# Final system prune (removes everything unused)
echo "🔥 Running system prune..."
docker system prune -af --volumes
echo ""

echo "✅ Docker cleanup complete!"
echo ""
echo "📊 Current Docker state:"
echo "Containers: $(docker ps -a | wc -l) (including header)"
echo "Images: $(docker images | wc -l) (including header)"
echo "Volumes: $(docker volume ls | wc -l) (including header)"
echo "Networks: $(docker network ls | wc -l) (including header)"