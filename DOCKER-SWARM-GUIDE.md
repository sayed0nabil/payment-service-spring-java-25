# 🐳 Docker Compose Setup for TypeScript Payments API

## 🚀 **Quick Start**

### **Option 1: Using Docker swarm (Recommended)**
```bash
# Build and start the container

docker swarm init

docker service create --name payments-service-spring-swarm  --replicas 3 -p 3000:3000  payments-service-spring:latest

docker service scale payments-service-spring-swarm=5

docker service rm payments-service-spring-swarm
```