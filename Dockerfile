FROM nginx:alpine
COPY index.html manifest.webmanifest sw.js icon.svg /usr/share/nginx/html/
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
