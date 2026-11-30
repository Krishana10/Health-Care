# Stage 1: Build React Application
FROM node:20-slim AS build
WORKDIR /app

# Install dependencies with standard glibc
COPY package*.json ./
RUN npm install --prefer-offline --no-audit

# Copy source and build
COPY . .
RUN npm run build

# Stage 2: Production Nginx Server
FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
