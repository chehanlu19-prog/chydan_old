FROM mysql:8.0.22

LABEL MAINTAINER=xin.zh@sunyard.com

ENV TZ=Asia/Shanghai

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone