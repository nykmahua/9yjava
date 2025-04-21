FROM ewx_cloud/engine_jdk8

MAINTAINER vire@vire.cn

ENV LANG=C.UTF-8 LC_ALL=C.UTF-8
ENV NACOS_NAMESPACE=ewx
ENV NACOS_SERVER_ADDRESS=nacos:8848
ENV NACOS_GROUP=docker

ENV TMP_DIR="/app/tmp/"
ENV JVM_OPTS="-XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=128m -Xms1024m -Xmx1024m -Dfile.encoding=utf-8 -Djava.io.tmpdir=\${TMP_DIR} -Dspring.profiles.active=\${NACOS_GROUP} -Dnetworkaddress.cache.ttl=3 -Dnetworkaddress.cache.negative.ttl=0"


WORKDIR /app
ADD target/*.jar /app/

RUN echo "mkdir -p ${TMP_DIR} && export LD_PRELOAD=/app/jre/lib/aarch64/libjsig.so && java ${JVM_OPTS} -jar *.jar --init_case_dir=/app/scenario/" > /entrypoint.sh
ENTRYPOINT ["sh", "-c", "[ -z \"$KUBERNETES_SERVICE_HOST\" ] && (until curl -s http://${NACOS_SERVER_ADDRESS} > /dev/null ; do echo \"nacos not start, wait 1s ...\" && sleep 1; done ) ; bash download_plugin.sh && bash /entrypoint.sh"]
