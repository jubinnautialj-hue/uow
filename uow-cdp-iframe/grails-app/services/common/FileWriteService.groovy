package common

import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVPrinter
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value

import java.nio.charset.Charset

class FileWriteService {

    @Value('${rootDirectory.asyncVehicle}')
    String csvFilePath

    def synchronized writeCsv(List<String[]> data, String filePath,String fileName) {
        boolean isOk = true

        File file = new File(filePath);
        log.info("pathname: ${filePath}")
        if (!file.exists()) {
            file.mkdirs()
        }
        //String fileName="goods_uuid_mapping.csv"
        //是否覆盖已有文件
        File csvFile = new File(filePath+File.separator+fileName)
        if (!csvFile.exists()) {
            log.info("csvFile not exists");
            try {
                csvFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        //是否覆盖已有文件
        CSVPrinter printer = null;
        try {
            //初始化csvformat
            CSVFormat formator = CSVFormat.DEFAULT;
            //创建FileWriter对象
            BufferedWriter fileWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filePath+File.separator+fileName, true), Charset.forName("UTF-8")));
            //创建CSVPrinter对象
            printer = new CSVPrinter(fileWriter, formator);
            if (null != data) {
                //循环写入数据
                for (String[] lineData : data) {
                    printer.printRecord(lineData);
                }
            }
        } catch (Exception e) {
            isOk = false
            log.error("CSV-file-create-fail,文件路径: ${filePath+File.separator+fileName}")
            log.error(e.getMessage())
        } finally {
            if (printer != null) {
                printer.flush();
                printer.close();
            } else {
                log.error("CSVPrinter 获取失败,文件路径: ${filePath+File.separator+fileName}")
            }
        }
        log.info("CSV-file-create-success,文件路径:${filePath+File.separator+fileName}")
        return isOk
    }
}
