# Etapa de construcción - USAR NODE 20
FROM node:20-alpine AS build
WORKDIR /app

# Copiar archivos de dependencias
COPY package*.json ./

# Instalar dependencias
RUN npm install --legacy-peer-deps

# Copiar el resto de la aplicación
COPY . .

# Construir la aplicación Angular para producción
RUN npm run build --configuration=production

# Etapa de producción
FROM nginx:alpine

# Copiar los archivos construidos (RUTA CORRECTA según tu salida)
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html

# Copiar configuración personalizada de nginx
COPY nginx.conf /etc/nginx/nginx.conf

# Exponer puerto
EXPOSE 80
