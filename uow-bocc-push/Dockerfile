FROM nexus.xsio.cn/alpine-oraclejdk8-test:8u221v1

WORKDIR /opt/

# used by start.sh
ENV WAR=uow-boccpush-latest.war \
    ENV=test \
    SERVICE_NAME=uow-boccpush

COPY start.sh* build/libs/${WAR} /opt/

RUN chmod +x start.sh

CMD ["./start.sh"]
