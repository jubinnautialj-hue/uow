FROM registry.cn-hangzhou.aliyuncs.com/clab-docker/alpine-oraclejdk8

WORKDIR /opt/

ENV WAR=uow-m2adapter-latest.war \
    ENV=test \
    SERVICE_NAME=uow-m2adapter

ADD build/libs/uow-m2adapter-latest.war /opt/uow-m2adapter-latest.war

CMD ["./start.sh"]

