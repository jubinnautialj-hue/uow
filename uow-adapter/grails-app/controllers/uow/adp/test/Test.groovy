package uow.adp.test

import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVPrinter
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat

import java.nio.charset.Charset

class Test {
    public static void main(String[] args) {
   /*   String  s="M,1957-02-15,8615801302071,CN,北京市,朝阳区,,00278f30e34644f56288dd408528f086@4,大屯,3,1-1ORE3U7,1,0,99822629388        102153628400    80859343184     114852626162    81264638046,啸,1-1ORE3U7-        1-1ORE3U7,,110108198506162217,李,,,0RAOZR82BG   3AB30E93143D45A2953BB248A16244B2        0PAOZR7Y3U      9F3BFDBC7FD745CFB933ECE4F0DC8F68,0,,2    0       3,1-1ORE3U7-,2,2,,,XIAO LI,0,2,2,2,,,0776483939aa434aa3416c30a998e448,2,1,user_info,20200913,user_info_1599926400000"
        def valueArr = s.split(",") as String[]
        println(valueArr.size())
        println("-----")*/


        DateTime d= DateTime.parse("2020-08-20 10:00:00", DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8)
        println(d)
        println("----------")
    }
    def static writeCsv(String[] headers, List<String[]> data, String filePath, boolean isCover) {
        boolean isOk = true
        //是否覆盖已有文件
        File file = new File(filePath)
        if (file.isFile() && isCover) {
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
        } finally {
            if (printer != null) {
                printer.flush();
                printer.close();
            } else {
            }
        }
        return isOk
    }
}
