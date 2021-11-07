FROM mysql:8.0.22

MAINTAINER woopay(wangiegie@gmail.com)

ENV TZ=Asia/Shanghai

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

COPY ./1schema.sql /docker-entrypoint-initdb.d

COPY ./2woopayx.sql /docker-entrypoint-initdb.d

COPY ./3woopayx_ac.sql /docker-entrypoint-initdb.d

COPY ./4woopayx_job.sql /docker-entrypoint-initdb.d

COPY ./5woopayx_mp.sql /docker-entrypoint-initdb.d

COPY ./6woopayx_config.sql /docker-entrypoint-initdb.d

COPY ./7woopayx_pay.sql /docker-entrypoint-initdb.d

COPY ./8woopayx_codegen.sql /docker-entrypoint-initdb.d