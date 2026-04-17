package cdp

import common.EncryptUtil
import common.LogFileUtil
import common.TimeUtils
import constants.Constants
import constants.ErrorCode
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVPrinter
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.springframework.beans.factory.annotation.Value

import java.nio.charset.Charset

class TeleServiceThirtyV2DataService extends CdpKafkaConsumerManager {

    @Value('${cdpKafkaServerv2.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafka.tele_service_thirty-v2.topic}')
    String topic

    @Value('${kafka.tele_service_thirty-v2.groupId}')
    String group

    @Value('${filePath.tele_service_thirty-v2}')
    String filePath

    @Value('${logFilePath}')
    String logFilePath


    @Override
    void init() {
        try {
            log.info("CdpteleServiceThirtyFileDataService init bootstrapServers:${bootstrapServers}  groupId:${group}  topic:${topic}")
            Properties props = new Properties();
            props.setProperty("bootstrap.servers", bootstrapServers);
            props.setProperty("group.id", group);
            props.setProperty("enable.auto.commit", Constants.CONSUMER_ENABLE_AUTO_COMMIT);
            props.setProperty("auto.commit.interval.ms", Constants.CONSUMER_AUTO_COMMIT_INTERVAL_MS);
            props.setProperty("session.timeout.ms", Constants.CONSUMER_SESSION_TIMEOUT_MS);
            props.setProperty("auto.offset.reset", "earliest");
            props.setProperty(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer");
            props.setProperty(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer");
            List<String> list = new ArrayList<String>();
            list.add(topic)
            KafkaConsumer<String, String> consumer = new KafkaConsumer<String, String>(props);
            consumer.subscribe(list)
            while (true) {
                Thread.sleep(700)
                def records = consumer.poll(Constants.CONSUMER_POLL_TIME_OUT);
                processKafkaMessage(records)

            }
        } catch (Exception e) {
            log.error("CdpteleServiceThirtyFileDataService-Exception:${e.message}", e)
        }
    }


    @Override
    void processKafkaMessage(Object records) throws Exception {
        def currentDate = new Date();
        String dataStr = TimeUtils.transUTCToBeijing(currentDate, "yyyy-MM-dd")
        List<String[]> data = new ArrayList<String[]>();
        long startTime = System.currentTimeMillis();
        records.eachWithIndex { record, i ->
            if (record.value()) {
                try {
                    def decRecord = EncryptUtil.decrypt(record.value(), Constants.CDP_DECRYPT_KEY);
                    log.info("teleServiceThirtyDecryptRecord:${decRecord} ")
                    def valueArr = decRecord.split(",") as String[]
                    if (valueArr.size() == Constants.TELE_SERVICE_THIRTY_LENGTH_FORMAT_KEY.toInteger()) {
                        data.add(valueArr)
                    } else {
                        log.info("teleServiceThirtyRecord-incorrect:${decRecord} size:${valueArr.size()} incorrect")
                    }
                } catch (Exception e) {
                    log.error("record:${record.value()}  teleServiceThirty-decrypt-fail:${e.message}", e)
                    LogFileUtil.generateLog(logFilePath, "tele_service_thirty", ErrorCode.DECRYPT_ERROR, record.value())
                }
            }
        }
        def recordSize = records.size()
        def dataSize = data.size();
        long endTime = System.currentTimeMillis();
        log.info("CdpteleServiceThirtyRecordsSize:${recordSize} dataSize:${dataSize} kafka-data-time:${(endTime - startTime) / 1000} s")

        if (dataSize > 0) {
            //获取当前topic 数据的存储目录
            String realPath = filePath + "/" + dataStr;
            File file = new File(realPath)
            if (!file.isDirectory()) {
                file.mkdirs()
            }
            String pathFile = realPath + "/tele_service_thirty" + dataStr + ".csv"
            //写入temp
            def header = [] as String[]
            boolean isOk = writeCsv(header, data, pathFile, false)
            if (isOk) {
                log.info("teleServiceFileDataServiceTemp:${pathFile} 写入成功")
            }
        }
    }


    def synchronized writeCsv(String[] headers, List<String[]> data, String filePath, boolean isCover) {
        boolean isOk = true
        //是否覆盖已有文件
        File file = new File(filePath)
        if (file.isFile() && isCover) {
            log.info("filePath:${filePath} 已有文件 is-deleted")
            file.delete()
        }
        CSVPrinter printer = null;
        try {
            //初始化csvformat
            CSVFormat formator = CSVFormat.DEFAULT;
            //创建FileWriter对象
            BufferedWriter fileWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filePath, true), Charset.forName("UTF-8")));
            //创建CSVPrinter对象
            printer = new CSVPrinter(fileWriter, formator);
            //写入列头数据
            if (headers.length > 0) {
                printer.printRecord(headers);
            }
            if (null != data) {
                //循环写入数据
                for (String[] lineData : data) {
                    printer.printRecord(lineData);
                }
            }
        } catch (Exception e) {
            isOk = false
            log.error("CSV-file-create-fail,文件路径: ${filePath}, ${e.message}", e)
        } finally {
            if (printer != null) {
                printer.flush();
                printer.close();
            } else {
                log.error("CSVPrinter 获取失败,文件路径: ${filePath}")
            }
        }
        log.info("CSV-file-create-success,文件路径:${filePath}")
        return isOk
    }
}
