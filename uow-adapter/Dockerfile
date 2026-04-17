FROM registry.cn-hangzhou.aliyuncs.com/clab-docker/alpine-oraclejdk8

WORKDIR /opt/

ENV WAR=uow-adapter-latest.war \
    ENV=test \
    SERVICE_NAME=uow-adapter

ADD build/libs/uow-adapter-latest.war /opt/uow-adapter-latest.war

CMD ["./start.sh"]

