FROM registry.cn-hangzhou.aliyuncs.com/clab-docker/alpine-oraclejdk8

WORKDIR /opt/

# used by start.sh
ENV JAR=uow-email-adapter-latest.jar \
    ENV=test \
    SERVICE_NAME=uow-email-adapter

COPY start.sh* build/libs/${JAR} /opt/

RUN chmod +x start.sh

CMD ["./start.sh"]
