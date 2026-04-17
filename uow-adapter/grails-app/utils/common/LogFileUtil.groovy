package common


import groovy.util.logging.Slf4j

@Slf4j
class LogFileUtil {
    static synchronized generateLog(def path, def logName, def errorCode, def content) {
        try {
            StringBuffer logContent = new StringBuffer()
            def currentDate = new Date();
            logContent.append(errorCode).append(",").append(content)
            File filePathDir = new File(path)
            if (!filePathDir.isDirectory()) {
                filePathDir.mkdirs()
            }
            log.info("logContent:${logContent.toString()}")
            String dataStr = TimeUtils.transUTCToBeijing(currentDate, "yyyy-MM-dd")
            StringBuffer filePath = new StringBuffer()
            filePath.append(path).append("/").append(logName).append("-").append(dataStr).append(".log")
            log.info("logFilePath:${filePath.toString()}")
            File file = new File(filePath.toString())
            file.append(logContent.toString() + "\n")
        } catch (Exception e) {
            log.error("LogFileUtil-fail:${e.message}", e)
        }
    }
}
