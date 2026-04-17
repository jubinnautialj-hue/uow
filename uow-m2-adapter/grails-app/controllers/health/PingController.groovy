package health

import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class PingController {
    private getVersion(){
        final String BUILD_INFO_FILE = 'build.info'
        Properties configProperties = new Properties();
        try {
            InputStream inputStream = this.getClass().getClassLoader().getResourceAsStream(BUILD_INFO_FILE);
            if(inputStream) {
                configProperties.load(inputStream);
            } else {
                log.warn("found no $BUILD_INFO_FILE")
            }
        } catch(Exception e){
            log.error("failed to load $BUILD_INFO_FILE", e)
        }

        return configProperties.asImmutable()
    }

    private getHeaders(){
        def headers = [:]
        Enumeration names = request.getHeaderNames()
        while(names.hasMoreElements()){
            def name = names.nextElement()
            headers.put("${name}".toString(), request.getHeader(name))
        }
        return  headers
    }

    def pong() {


        log.info("m2adapterPing now...")
        return render( text : "pong")
    }}
