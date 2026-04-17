package common

import constants.Constants
import groovy.util.logging.Slf4j
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import org.apache.commons.csv.CSVPrinter
import org.apache.commons.csv.CSVRecord

import java.nio.charset.Charset
import java.text.SimpleDateFormat

/**
 * Created by stf on 2020/6/18
 */
@Slf4j
class CsvUtils {

    /**
     *
     * @param headers
     * @param data
     * @param filePath
     * @param isCover  true 表示如果filePath的文件已经存在,那么会删除原来的文件  false 表示如果filePath的文件已经存在,那么会在原来文件内容的基础上追加内容
     * @return
     */
    static def synchronized  writeCsv(String[] headers,List<String[]> data,String filePath,boolean  isCover) {
        boolean isOk=true
        //是否覆盖已有文件
        File file = new File(filePath)
        if(file.isFile() && isCover){
            log.info("filePath:${filePath} 已有文件 is-deleted")
            file.delete()
        }
        CSVPrinter printer=null;
        try {
             //初始化csvformat
            CSVFormat formator = CSVFormat.DEFAULT;
            //创建FileWriter对象
            BufferedWriter fileWriter = new BufferedWriter (new OutputStreamWriter (new FileOutputStream (filePath,true),Charset.forName("UTF-8")));
            //创建CSVPrinter对象
            printer=new CSVPrinter(fileWriter,formator);
            //写入列头数据
            if(headers.length >0){
                printer.printRecord(headers);
            }
            if(null!=data){
                //循环写入数据
                for(String[] lineData:data){
                    printer.printRecord(lineData);
                }
            }
        } catch (Exception e) {
            isOk=false
            log.error("CSV-file-create-fail,文件路径: ${filePath}")
            log.error(e.getMessage())
        }finally {
            if(printer != null){
                printer.flush();
                printer.close();
            }else{
                log.error("CSVPrinter 获取失败,文件路径: ${filePath}")
            }
        }
        log.info("CSV-file-create-success,文件路径:${filePath}")
        return  isOk
    }
/*    static def readCsv(String filePath) {
        log.info("readCsv filePath:${filePath}")
        BufferedReader fileReader=null
        CSVParser parser=null
        List<CSVRecord> records=null
        try {
            log.info("csv begin read")
             //创建CSVFormat
            // CSVFormat formator = CSVFormat.DEFAULT.withHeader(headers);
            CSVFormat formator = CSVFormat.DEFAULT.withHeader([]);
            fileReader = new BufferedReader(new InputStreamReader(new FileInputStream(filePath), Charset.forName("GBK")));
            //创建CSVParser对象
            parser=new CSVParser(fileReader,formator);
            records=parser.getRecords();
            log.info("csv read over")
        } catch (Exception e) {
            log.error("readCsv读取失败,文件路径: ${filePath}")
            log.error(e.getMessage())
        } finally {
            if(parser !=null){
                log.info("parser !=null")
                parser.close();
            }else{
                log.error("CSVParser 获取失败,文件路径: ${filePath}")
            }
            if(fileReader !=null){
                log.info("fileReader !=null")
                fileReader.close();
            }else{
                log.error("BufferedReader 获取失败,文件路径: ${filePath}")
            }
        }
        return records
    }*/

}
