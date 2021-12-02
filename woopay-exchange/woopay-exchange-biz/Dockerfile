FROM pig4cloud/java:8-jre

LABEL MAINTAINER=xin.zh@sunyard.com

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms128m -Xmx256m -Djava.security.egd=file:/dev/./urandom"

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

RUN mkdir -p /woopay-exchange

WORKDIR /woopay-exchange

EXPOSE 8001

ADD ./woopay-exchange-biz.jar ./

CMD sleep 180;java $JAVA_OPTS -jar woopay-exchange-biz.jar
