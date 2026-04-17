FROM registry.cn-hangzhou.aliyuncs.com/clab-docker/alpine-oraclejdk8
WORKDIR /opt/
#编译好的包名需要与jenkinsfile里写的包名一样
#service_name需要与jenkinsfile里写的一样
ENV WAR=uow-common-latest.war  \
    ENV=test \
    SERVICE_NAME=uow-common
COPY start.sh*  /opt/
COPY  build/libs/${WAR} /opt/
RUN chmod +x start.sh
CMD ["./start.sh"]
