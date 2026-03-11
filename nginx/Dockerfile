# 使用官方的 Nginx 镜像
FROM nginx:latest

# 移除默认的 Nginx 配置
RUN rm /etc/nginx/conf.d/default.conf

# 复制自定义的 Nginx 配置
COPY nginx.conf /etc/nginx/conf.d/
