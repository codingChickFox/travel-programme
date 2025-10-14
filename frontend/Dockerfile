# Build stage
FROM node:20 AS build
WORKDIR /app

# Copy package files
COPY package*.json ./

# Install dependencies  
# Note: Using --omit=dev skips devDependencies like Cypress which aren't needed for build
RUN npm ci --legacy-peer-deps --omit=dev 2>&1 || npm install --legacy-peer-deps --omit=dev 2>&1

# Copy source code
COPY . .

# Build the application
RUN CI=false npm run build

# Runtime stage - serve with nginx
FROM nginx:1.25-alpine
WORKDIR /usr/share/nginx/html

# Remove default nginx static assets
RUN rm -rf ./*

# Copy built application from build stage
COPY --from=build /app/build .

# Copy nginx configuration
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Copy env substitution script
COPY env-config.sh /docker-entrypoint.d/env-config.sh
RUN chmod +x /docker-entrypoint.d/env-config.sh

# Expose port
EXPOSE 80

# The nginx image's entrypoint will run the env-config.sh script automatically
