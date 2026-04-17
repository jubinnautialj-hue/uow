FROM registry.cn-hangzhou.aliyuncs.com/clab-docker/alpine-oraclejdk8

WORKDIR /opt/

ENV WAR=uow-job-latest.war \
    ENV=test \
    SERVICE_NAME=uow-job

ADD build/libs/uow-job-latest.war /opt/uow-job-latest.war

CMD ["./start.sh"]

