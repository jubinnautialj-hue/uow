FROM registry.cn-hangzhou.aliyuncs.com/clab-docker/alpine-oraclejdk8

WORKDIR /opt/

ENV WAR=extmms-latest.war \
    ENV=test \
    SERVICE_NAME=extbmwmms

ADD build/libs/extmms-latest.war /opt/extmms-latest.war

CMD ["./start.sh"]