FROM registry.cn-hangzhou.aliyuncs.com/clab-docker/alpine-oraclejdk8

WORKDIR /opt/

# used by start.sh
ENV WAR=uow-mini-program-latest.war \
    ENV=test \
    SERVICE_NAME=uow-mini-program

COPY start.sh* build/libs/${WAR} /opt/

RUN chmod +x start.sh

CMD ["./start.sh"]
