# ---------- stage 1 build the angular app ----------
# node is only needed to build the static files not to serve them
FROM node:26-alpine AS build
WORKDIR /app

# same trick as the java dockerfile copy the dependency list first
# so npm ci only runs again when package.json or the lock file changes
COPY package.json package-lock.json ./
# ci installs exactly what the lock file says (repeatable) unlike npm install which can update it
RUN npm ci

COPY . .
# production build minifies the code and writes it to dist/frontend/browser
RUN npx ng build --configuration production

# ---------- stage 2 serve the files ----------
# just nginx and the built files no node no source no node_modules
FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html
EXPOSE 80
# no ENTRYPOINT needed the nginx image already starts nginx
