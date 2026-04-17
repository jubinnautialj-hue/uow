FROM registry.cn-hangzhou.aliyuncs.com/clab-docker/alpine-oraclejdk8

WORKDIR /opt/

# used by start.sh
ENV WAR=extbannerrt-latest.war \
    ENV=test \
    SERVICE_NAME=extbannerrt

COPY start.sh* build/libs/${WAR} /opt/
RUN chmod +x start.sh

CMD ["./start.sh"]
