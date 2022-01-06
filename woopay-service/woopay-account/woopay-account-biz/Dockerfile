FROM pig4cloud/java:8-jre

LABEL MAINTAINER=xin.zh@sunyard.com

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms512m -Xmx1024m -Djava.security.egd=file:/dev/./urandom"

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

RUN mkdir -p /woopay-account

WORKDIR /woopay-account

EXPOSE 9002

ADD ./woopay-account-biz.jar ./

CMD sleep 60;java $JAVA_OPTS -jar woopay-account-biz.jar
