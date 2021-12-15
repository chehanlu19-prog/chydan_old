FROM pig4cloud/java:8-jre

LABEL MAINTAINER=xin.zh@sunyard.com

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms512m -Xmx1024m -Djava.security.egd=file:/dev/./urandom"

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

RUN mkdir -p /woopay-channel-cpcn

WORKDIR /woopay-channel-cpcn

EXPOSE 9090

ADD ./woopay-channel-cpcn.jar ./
ADD ./paytest_gm.cer ./
ADD ./test_gm.sm2 ./

CMD sleep 60;java $JAVA_OPTS -jar woopay-channel-cpcn.jar
