import ch.qos.logback.classic.AsyncAppender
import ch.qos.logback.core.util.FileSize
import grails.util.BuildSettings
import grails.util.Environment
import groovy.json.JsonBuilder
import org.springframework.boot.logging.logback.ColorConverter
import org.springframework.boot.logging.logback.WhitespaceThrowableProxyConverter

import java.nio.charset.StandardCharsets

conversionRule 'clr', ColorConverter
conversionRule 'wex', WhitespaceThrowableProxyConverter


def LOG_LEVEL_PATTERN = System.getProperty("LOG_LEVEL_PATTERN")?:'%5p'
def PID = System.getProperty("PID")?:"- "
def LOG_EXCEPTION_CONVERSION_WORD = System.getProperty("LOG_EXCEPTION_CONVERSION_WORD")?:'%xEx'
def CONSOLE_LOG_PATTERN = "%clr(%d{yyyy-MM-dd HH:mm:ss.SSS}){faint} " +
        "%clr(${LOG_LEVEL_PATTERN}) %clr(${PID}){magenta} " +
        "%clr(---){faint} %clr([%15.15t]){faint}" +
        "%clr(%-40.40logger{39}){cyan} " +
        "%clr(:){faint} %m%n${LOG_EXCEPTION_CONVERSION_WORD}"

appender('STDOUT', ConsoleAppender) {
    encoder(PatternLayoutEncoder) {
        charset = StandardCharsets.UTF_8
        pattern = CONSOLE_LOG_PATTERN
    }
}


def service ="uow-common"
def logdir = "/opt/log/stash/${service}/"
def logFile = "${logdir}/${service}.log"

def additionalFields = new JsonBuilder([
        "env": System.getProperty("grails.env"),
        "service": service
]).toPrettyString()

appender("FILE", RollingFileAppender) {
    file = logFile
    encoder(net.logstash.logback.encoder.LogstashEncoder) {
        customFields = additionalFields
        includeMdc = true
    }
    rollingPolicy(SizeAndTimeBasedRollingPolicy) {
        fileNamePattern = "${logdir}/${service}-%d{yyyy-MM-dd-HH}.%i.gz"
        maxFileSize = "800MB"
        maxHistory = 48
        totalSizeCap = FileSize.valueOf("64GB")
    }
}

appender("ASYNC", AsyncAppender) {
    appenderRef("FILE")
    queueSize = 524288
    discardingThreshold = 32768
}

def targetDir = BuildSettings.TARGET_DIR
if (Environment.isDevelopmentMode() && targetDir != null) {
    appender("FULL_STACKTRACE", FileAppender) {
        file = "${targetDir}/stacktrace.log"
        append = true
        encoder(PatternLayoutEncoder) {
            charset = StandardCharsets.UTF_8
            pattern = "%level %logger - %msg%n"
        }
    }
    logger("StackTrace", ERROR, ['FULL_STACKTRACE'], false)
}
if (Environment.isDevelopmentMode()) {
    root(INFO, ["ASYNC"])
    root(INFO, ['STDOUT'])
} else {
    root(INFO, ["ASYNC"])
}

logger('org.apache.kafka.clients.FetchSessionHandler', WARN)
