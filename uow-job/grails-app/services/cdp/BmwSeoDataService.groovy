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

class BmwSeoDataService extends CdpKafkaConsumerManager {
    @Value('${cdpKafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafka.bmw_seo.topic}')
    String bmwSeoTopic

    @Value('${kafka.bmw_seo.groupId}')
    String bmwSeoGroupId

    @Value('${filePath.bmw_seo}')
    String filePath

    @Value('${logFilePath}')
    String logFilePath

    @Override
    void init() {
        try {
            log.info("seoFileDataService init bootstrapServers:${bootstrapServers}  groupId:${bmwSeoGroupId}  topic:${bmwSeoTopic}")
            Properties props = new Properties();
            props.setProperty("bootstrap.servers", bootstrapServers);
            props.setProperty("group.id", bmwSeoGroupId);
            props.setProperty("enable.auto.commit", Constants.CONSUMER_ENABLE_AUTO_COMMIT);
            props.setProperty("auto.commit.interval.ms", Constants.CONSUMER_AUTO_COMMIT_INTERVAL_MS);
            props.setProperty("session.timeout.ms", Constants.CONSUMER_SESSION_TIMEOUT_MS);
            props.setProperty("auto.offset.reset", "earliest");
            props.setProperty(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer");
            props.setProperty(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer");
            List<String> list = new ArrayList<String>();
            list.add(bmwSeoTopic)
            KafkaConsumer<String, String> consumer = new KafkaConsumer<String, String>(props);
            consumer.subscribe(list)
            /* consumer.assign(Arrays.asList(new TopicPartition(seoTopic, 0)));
                 //不改变当前offset，指定从这个topic和partition的开始位置获取。
             consumer.seekToBeginning(Arrays.asList(new TopicPartition(seoTopic, 0)));*/
            while (true) {
                Thread.sleep(700)
                def records = consumer.poll(Constants.CONSUMER_POLL_TIME_OUT);
                processKafkaMessage(records)

            }
        } catch (Exception e) {
            log.error("seoFileDataService-Exception:${e.message}", e)
        }

    }

    @Override
    void processKafkaMessage(Object records) throws Exception {
        def currentDate = new Date();
        String dataStr = TimeUtils.transUTCToBeijing(currentDate, "yyyy-MM-dd")
        String currentFullDate = getCurrentFullDate();
        List<String[]> data = new ArrayList<String[]>();
        long startTime = System.currentTimeMillis();
        records.eachWithIndex { record, i ->
            if (record.value()) {
                try {
                    def decRecord = EncryptUtil.decrypt(record.value(), Constants.CDP_DECRYPT_KEY);
                    log.info("${currentFullDate}| seDecryptRecord:${decRecord} ")
                    def valueArr = decRecord.split(",") as String[]
                    if (valueArr.size() == Constants.SEO_LENGTH_FORMAT_KEY.toInteger()) {
                        data.add(valueArr)
                    } else {
                        log.info("${currentFullDate}| seRecord-incorrect:${decRecord} size:${valueArr.size()} incorrect")
                    }
                } catch (Exception e) {
                    log.error("${currentFullDate}| record:${record.value()}  se-decrypt-fail:${e.message}", e)
                    LogFileUtil.generateLog(logFilePath, "bmw_seo", ErrorCode.DECRYPT_ERROR, record.value())
                }
            }
        }
        def recordSize = records.size()
        def dataSize = data.size();
        long endTime = System.currentTimeMillis();
        log.info("${currentFullDate}| seoFileDataRecordsSize:${recordSize} dataSize:${dataSize} kafka-data-time:${(endTime - startTime) / 1000} s")

        if (dataSize > 0) {
            log.info("---------seBegin-deal-kafka-data--------")
            //获取当前topic 数据的存储目录
            String realPath = filePath + "/" + dataStr;
            File file = new File(realPath)
            if (!file.isDirectory()) {
                file.mkdirs()
            }
            String pathFile = realPath + "/seo_" + dataStr + ".csv"
            //写入temp
            def header = [] as String[]
            boolean isOk = writeCsv(header, data, pathFile, false)
            if (isOk) {
                log.info("${currentFullDate}| seoFileDataServiceTemp:${pathFile} 写入成功")
            }
        }
    }

    def getCurrentFullDate() {
        def currentDate = new Date();
        String dataStr = TimeUtils.transUTCToBeijing(currentDate, "yyyy-MM-dd HH:mm:ss")
        return dataStr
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
