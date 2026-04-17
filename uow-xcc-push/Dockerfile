FROM registry.cn-hangzhou.aliyuncs.com/clab-docker/alpine-oraclejdk8

WORKDIR /opt/

# used by start.sh
ENV WAR=uow-xcc-push-latest.war \
    ENV=test \
    SERVICE_NAME=uow-xcc-push

COPY start.sh* build/libs/${WAR} /opt/
COPY xcc.cer  /usr/lib/jvm/default-jvm/jre/lib/security/

RUN chmod +x start.sh

CMD ["./start.sh"]
