FROM registry.cn-hangzhou.aliyuncs.com/clab-docker/alpine-oraclejdk8

WORKDIR /opt/

# used by start.sh
ENV JAR=uow-voc-latest.jar \
    ENV=test \
    SERVICE_NAME=uow-voc

COPY start.sh* build/libs/${JAR} /opt/

RUN chmod +x start.sh

CMD ["./start.sh"]
