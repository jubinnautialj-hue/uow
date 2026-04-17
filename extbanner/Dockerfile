FROM registry.cn-hangzhou.aliyuncs.com/clab-docker/alpine-oraclejdk8

WORKDIR /opt/

# used by start.sh
ENV WAR=extbanner-latest.war \
    ENV=test \
    SERVICE_NAME=extbanner

COPY start.sh* build/libs/${WAR} /opt/
RUN chmod +x start.sh

CMD ["./start.sh"]
