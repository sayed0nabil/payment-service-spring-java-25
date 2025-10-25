# 🐳 Docker Setup for TypeScript Payments API

## 📋 **What This Docker Setup Includes**

- ✅ **Multi-stage build** for optimized image size
- ✅ **Unit tests** run during build process
- ✅ **TypeScript compilation**
- ✅ **Security** with non-root user
- ✅ **Health checks** for container monitoring
- ✅ **Production-ready** configuration

## 🚀 **Quick Start**

### **Option 1: Using Docker Compose (Recommended)**
```bash
# Build and start the container
docker-compose up --build

# Run in background
docker-compose up -d --build

# View logs
docker-compose logs -f

# Stop the container
docker-compose down
```

### **Option 2: Using Docker Commands**
```bash
# Build the image
docker build -t payments-service-spring .

# Run the container
docker run -p 3000:3000 payments-service-spring

# Run in background
docker run -d -p 3000:3000 --name payments-service-spring payments-service-spring

# View logs
docker logs -f payments-service-spring

# Stop the container
docker stop payments-service-spring
```

## 🧪 **What Happens During Build**

1. **Stage 1 (Builder)**:
    - Installs all dependencies (including dev dependencies)
    - Copies TypeScript source code
    - Compiles TypeScript to JavaScript
    - Runs all unit tests
    - Build fails if tests fail

2. **Stage 2 (Production)**:
    - Installs only production dependencies
    - Copies compiled JavaScript from builder stage
    - Creates secure non-root user
    - Sets up health checks
    - Starts the server

## 🔍 **Testing the API**

Once the container is running, test the API:

```bash
# Health check
curl http://localhost:3000/health

# Get all payments
curl http://localhost:3000/api/payments

# Create new payment
curl -X POST http://localhost:3000/api/payments \
  -H "Content-Type: application/json" \
  -d '{"customerName":"Docker User","product":"Docker Product","quantity":1,"totalPrice":99.99}'

# Get statistics
curl http://localhost:3000/api/payments/statistics
```

## 📊 **Container Health**

The container includes health checks that verify:
- Server is responding on port 3000
- Health endpoint returns 200 status
- Checks every 30 seconds

## 🛠️ **Development vs Production**

### **Development**
```bash
# Run with hot reload (not in Docker)
npm run devor
```

### **Production (Docker)**
```bash
# Run in Docker container
docker-compose up --build
```

## 🔧 **Docker Commands Reference**

```bash
# Build image
docker build -t payments-api .

# Run container
docker run -p 3000:3000 payments-api

# Run with environment variables
docker run -p 3000:3000 -e NODE_ENV=production payments-api

# Run in background
docker run -d -p 3000:3000 --name payments-api payments-api

# View container logs
docker logs payments-api

# Execute commands in running container
docker exec -it payments-api sh

# Stop container
docker stop payments-api

# Remove container
docker rm payments-api

# Remove image
docker rmi payments-api
```

## 📁 **Files Created**

- `Dockerfile` - Multi-stage build configuration
- `docker-compose.yml` - Container orchestration
- `.dockerignore` - Files to exclude from build

## 🎯 **Key Features**

- **Security**: Runs as non-root user
- **Optimization**: Multi-stage build reduces image size
- **Testing**: Unit tests run during build
- **Monitoring**: Built-in health checks
- **Production**: Only production dependencies in final image

## 🚨 **Troubleshooting**

### **Build Fails on Tests**
- Check that all tests pass locally: `npm test`
- Fix any failing tests before building Docker image

### **Container Won't Start**
- Check logs: `docker logs payments-api`
- Verify port 3000 is available
- Ensure Docker is running

### **API Not Accessible**f
- Verify container is running: `docker ps`
- Check port mapping: `docker port payments-api`
- Test health endpoint: `curl http://localhost:3000/health`

## 🎉 **Success!**

Your TypeScript Payments API is now containerized and ready for deployment! The Docker setup ensures:
- ✅ All tests pass before deployment
- ✅ Optimized production image
- ✅ Secure container execution
- ✅ Health monitoring
- ✅ Easy deployment and scaling
