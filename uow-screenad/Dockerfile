FROM registry.cn-hangzhou.aliyuncs.com/clab-docker/alpine-oraclejdk8

WORKDIR /opt/

# used by start.sh
ENV WAR=uow-screenad-latest.war \
    ENV=test \
    SERVICE_NAME=uow-screenad

COPY start.sh* build/libs/${WAR} /opt/

RUN chmod +x start.sh

CMD ["./start.sh"]
