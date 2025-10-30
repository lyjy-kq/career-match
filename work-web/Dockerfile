# Frontend Dockerfile (Vite -> Nginx)

# 1) Build stage
FROM node:18-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm ci --silent || npm install --silent
COPY . .
RUN npm run build

# 2) Runtime stage
FROM nginx:alpine
RUN rm -f /etc/nginx/conf.d/default.conf && \
    /bin/sh -c 'echo "server {\n    listen 80;\n    server_name _;\n    location / {\n        root /usr/share/nginx/html;\n        try_files \\$uri \\$uri/ /index.html;\n    }\n    location /api/ {\n        proxy_pass http://backend:8080/;\n        proxy_set_header Host \\$host;\n        proxy_set_header X-Real-IP \\$remote_addr;\n        proxy_set_header X-Forwarded-For \\$proxy_add_x_forwarded_for;\n        proxy_set_header X-Forwarded-Proto \\$scheme;\n    }\n}" > /etc/nginx/conf.d/default.conf'
COPY --from=builder /app/dist /usr/share/nginx/html
EXPOSE 80
