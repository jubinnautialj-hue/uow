FROM registry.cn-hangzhou.aliyuncs.com/clab-docker/alpine-oraclejdk8

WORKDIR /opt/

ENV WAR=uow-smscenter-latest.war \
    ENV=test \
    SERVICE_NAME=uow-smscenter

ADD build/libs/uow-smscenter-latest.war /opt/uow-smscenter-latest.war

CMD ["./start.sh"]
