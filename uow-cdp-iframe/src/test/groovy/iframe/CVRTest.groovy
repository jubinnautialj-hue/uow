package iframe


import groovy.util.logging.Slf4j

@Slf4j
class CVRTest {
    static void main(String[] args) {
        try {
            def type
            def data = []
            new File("/Users/Look/Working/BMW-UOW/uow-cdp-iframe/src/test/groovy/iframe/a.csv").eachLine { line ->
                if (line == "CID" || line == "VIN" || line == "CID,VIN") {
                    type = line
                    return
                }

                if (line) {
                    if (type == "CID,VIN") {
                        line = line.split(",")[0]
                        type = "CID"
                    }
                    data << line
                    println("[data] type: ${type}, msg: ${data}")

                }
//                if (data) {
//                    idx++
//                    def msg = ["segmentId": 1, "listId": 2, "type": type, "idx": idx, "row": data.size(), "data": data]
//                    log.info("[UowSyncCustomerJob] msg: ${msg}")
//                    data.clear
//                }
            }
        } catch (Exception e) {
            println("listMembers failed:${e.message}")
        }
    }
}
