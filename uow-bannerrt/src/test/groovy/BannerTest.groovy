import groovy.json.JsonSlurper
import groovy.util.logging.Slf4j
import org.junit.Test

@Slf4j
class BannerTest {

    @Test
    void a() {
        def v1 = compareAppVersion("2.2.1", "2.2.2")
        compareAppVersion("2.2.2", "2.2.0")
        compareAppVersion("2.2", "2.2.2")
        compareAppVersion("2.3.1", "2.2.2")

        if (v1 < 0) {
            println("v1")
        }
    }

    @Test
    void b() {
        filterVersion()
    }

    def filterVersion() {
        def str = "{\n" +
                "  \"totalCount\": 1,\n" +
                "  \"result\": [\n" +
                "    {\n" +
                "      \"fileUrl\": \"https://mybmwclub-media-dev.bmw-emall.cn/bocc-dev/default/banner/0d9309ab-d9c7-43f4-8542-e3b782508766.jpg\",\n" +
                "      \"fileType\": 1,\n" +
                "      \"bannerFileTitle\": \"版本\",\n" +
                "      \"index\": 0,\n" +
                "      \"link\": \"https://www.bmw.com.cn/zh/index.html\",\n" +
                "      \"extra\": {},\n" +
                "      \"customProperty\": {\n" +
                "        \"AppVersion\": \"1.2.0\",\n" +
                "        \"AppVersionRequired\": \"<\",\n" +
                "        \"linkType\": \"1\"\n" +
                "      }\n" +
                "    }\n" +
                "  ]\n" +
                "}"

        def appVersion = "1.1.9"

        def resp = new JsonSlurper().parseText(str) as Map

        def result = []
        resp?.result.each { banner ->
            def operator = banner.customProperty?.AppVersionRequired
            def compareVersion = banner.customProperty?.AppVersion
            if (operator) {
                switch (operator) {
                    case ">=":
                        println(">=")
                        if (compareAppVersion(appVersion, compareVersion) >= 0) {
                            result << banner
                        }

                        break;
                    case "=":
                        if (compareAppVersion(appVersion, compareVersion) == 0) {
                            result << banner
                        }
                        println("==")
                        break
                    case "<":
                        if (compareAppVersion(appVersion, compareVersion) < 0) {
                            result << banner
                        }
                        break;
                }
            }
        }

        def res = [
                totalCount: result.size(),
                result    : result
        ]

        println("${res as Map}")
    }

    def compareAppVersion(String version1, String version2) {
        def v1 = version1.tokenize('.')
        def v2 = version2.tokenize('.')

        def commonIndices = Math.min(v1.size(), v2.size())

        def idx = 0, diff = 0
        while (idx < commonIndices
                && (diff = v1[idx].length() - v2[idx].length()) == 0
                && (diff = v1[idx].compareTo(v2[idx])) == 0) {
            ++idx;
        }

        diff = (diff != 0) ? diff : v1.size() - v2.size()

        println("$version1 $version2 $diff")
        return diff
    }
}
