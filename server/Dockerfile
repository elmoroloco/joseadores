FROM node:20-alpine
WORKDIR /app
COPY server/package*.json ./
RUN npm ci --omit=dev || npm i --omit=dev
COPY server/signaling.mjs ./
COPY public ./public
ENV WEB_DIR=/app/public PORT=8443 HOST=0.0.0.0 KEY=/app/key.pem CERT=/app/cert.pem
EXPOSE 8443
CMD ["sh","-c","test -f key.pem || openssl req -x509 -newkey rsa:2048 -keyout key.pem -out cert.pem -days 365 -nodes -subj /CN=benchremote >/dev/null 2>&1; node signaling.mjs"]
