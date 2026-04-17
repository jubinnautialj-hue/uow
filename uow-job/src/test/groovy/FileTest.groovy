import groovy.io.FileType
import org.apache.commons.lang3.StringUtils
import org.joda.time.DateTime

class FileTest {

    /*public static void main(String[] args) {
        def root = "/Users/Look/Working/BMW-UOW"
        String currentDay = DateTime.now().toString("yyyy-MM-dd");
        def filePath = StringUtils.join(root, "/", currentDay)

        def dir = new File(filePath)
        if (dir.exists()) {
            dir.traverse(type: FileType.FILES, nameFilter: ~/.*\.log/) {
                println it
                println it.name
//                it.eachWithIndex { line ->
//                    println line
//                }
            }
        }
        dir = new File("/Users/Look/Working/BMW-UOW/2020-08-25")
        if (!dir.exists()) {
            println "文件不存在"
        }
    }*/
}
