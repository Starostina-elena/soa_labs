FROM node:22-alpine AS build
WORKDIR /build
COPY client/package.json ./
RUN npm install --include=optional
COPY client/ .
RUN npm run build

FROM nginx:alpine
RUN apk add --no-cache openssl curl
COPY --from=build /build/dist /usr/share/nginx/html
COPY client/nginx.conf /etc/nginx/conf.d/default.conf
COPY client/certificates.sh /certificates.sh
