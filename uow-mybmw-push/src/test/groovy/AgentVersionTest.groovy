import grails.converters.JSON
import groovy.json.JsonSlurper
import groovy.util.logging.Slf4j
import org.junit.Test

@Slf4j
class AgentVersionTest {

    @Test
    void versions() {
        def str = "{\"ui\": [     {       \"name\": \"pushType\",       \"label\": \"Message Type\",       \"type\": \"string\",       \"displayType\": \"radio\",       \"value\": \"1\",       \"options\": [         {           \"key\": \"1\",           \"label\": \"App Push\"         },         {           \"key\": \"0\",           \"label\": \"Notification\"         },         {           \"key\": \"2\",           \"label\": \"All\"         }       ]     },     {       \"name\": \"campaignType\",       \"label\": \"Push Type\",       \"type\": \"string\",       \"displayType\": \"dropdown\",       \"value\": \"common\",       \"options\": [         {           \"key\": \"common\",           \"label\": \"common\"         },         {           \"key\": \"campaign\",           \"label\": \"campaign\"         }       ]     },     {       \"name\": \"agentType\",       \"label\": \"Agent Type\",       \"type\": \"string\",       \"displayType\": \"radio\",       \"value\": \"0\",       \"options\": [         {           \"key\": \"0\",           \"label\": \"All\"         },         {           \"key\": \"1\",           \"label\": \"Android\"         },         {           \"key\": \"2\",           \"label\": \"IOS\"         }       ]     },     {       \"name\": \"appVersionRequired\",       \"label\": \"Agent Version Required\",       \"type\": \"string\",       \"displayType\": \"dropdown\",       \"value\": \"gte\",       \"options\": [         {           \"key\": \"gte\",           \"label\": \">=\"         },         {           \"key\": \"le\",           \"label\": \"<\"         },         {           \"key\": \"e\",           \"label\": \"=\"         }       ]     },     {       \"name\": \"agentVersion\",       \"label\": \"Agent Version\",       \"type\": \"string\",       \"displayType\": \"dropdown\",       \"value\": \"11\",       \"options\": [         {           \"key\": \"11\",           \"label\": \"1.1\"         },         {           \"key\": \"10\",           \"label\": \"1.0\"         },         {           \"key\": \"12\",           \"label\": \"1.2\"         },         {           \"key\": \"13\",           \"label\": \"1.3\"         },         {           \"key\": \"14\",           \"label\": \"1.4\"         },         {           \"key\": \"15\",           \"label\": \"1.5\"         }       ]     },     {       \"name\": \"deepLink\",       \"label\": \"Deep Link\",       \"type\": \"string\",       \"displayType\": \"input\",       \"value\": \"\"     }   ] }"

        def parsedPluginMeta = new JsonSlurper().parseText(str) as Map
        println("versions: ${versions(parsedPluginMeta.ui)}")
        println("versions: ${versions(parsedPluginMeta.uii)}")
    }

    def versions(agentVersion) {
        def agentVersions = []

        agentVersion.find { it -> it?.name == "agentVersion" }?.options?.each { it ->
            agentVersions << it.key
        }
        return agentVersions.sort()
    }

    @Test
    void a() {
        def str = "{\"ui\": [     {       \"name\": \"pushType\",       \"label\": \"Message Type\",       \"type\": \"string\",       \"displayType\": \"radio\",       \"value\": \"1\",       \"options\": [         {           \"key\": \"1\",           \"label\": \"App Push\"         },         {           \"key\": \"0\",           \"label\": \"Notification\"         },         {           \"key\": \"2\",           \"label\": \"All\"         }       ]     },     {       \"name\": \"campaignType\",       \"label\": \"Push Type\",       \"type\": \"string\",       \"displayType\": \"dropdown\",       \"value\": \"common\",       \"options\": [         {           \"key\": \"common\",           \"label\": \"common\"         },         {           \"key\": \"campaign\",           \"label\": \"campaign\"         }       ]     },     {       \"name\": \"agentType\",       \"label\": \"Agent Type\",       \"type\": \"string\",       \"displayType\": \"radio\",       \"value\": \"0\",       \"options\": [         {           \"key\": \"0\",           \"label\": \"All\"         },         {           \"key\": \"1\",           \"label\": \"Android\"         },         {           \"key\": \"2\",           \"label\": \"IOS\"         }       ]     },     {       \"name\": \"appVersionRequired\",       \"label\": \"Agent Version Required\",       \"type\": \"string\",       \"displayType\": \"dropdown\",       \"value\": \"gte\",       \"options\": [         {           \"key\": \"gte\",           \"label\": \">=\"         },         {           \"key\": \"le\",           \"label\": \"<\"         },         {           \"key\": \"e\",           \"label\": \"=\"         }       ]     },     {       \"name\": \"agentVersion\",       \"label\": \"Agent Version\",       \"type\": \"string\",       \"displayType\": \"dropdown\",       \"value\": \"11\",       \"options\": [         {           \"key\": \"11\",           \"label\": \"1.1\"         },         {           \"key\": \"10\",           \"label\": \"1.0\"         },         {           \"key\": \"12\",           \"label\": \"1.2\"         },         {           \"key\": \"13\",           \"label\": \"1.3\"         },         {           \"key\": \"14\",           \"label\": \"1.4\"         },         {           \"key\": \"15\",           \"label\": \"1.5\"         }       ]     },     {       \"name\": \"deepLink\",       \"label\": \"Deep Link\",       \"type\": \"string\",       \"displayType\": \"input\",       \"value\": \"\"     }   ] }"

        def parsedPluginMeta = new JsonSlurper().parseText(str) as Map
        def versions = versions(parsedPluginMeta.ui)

        def payload = [
                usid       : "cid",
                msgTitle   : "title",
                msgDetail  : "content",
                redirectUrl: "template.deepLink()",
                picUrl     : "template.pic()",
                msgType    : "template.pushType()",
                pushType   : "template.campaignType()",
                agentType  : "template.agentType()"
        ]
        if ("") {
            payload.targetAgentVersions = filterVersions(">=", "11", versions)
        } else {
            payload.agentVersion = "template.agentVersion()"
        }
        println("payload: ${payload}")
    }

    @Test
    void filterVersions() {
        def str = "{\"ui\": [     {       \"name\": \"pushType\",       \"label\": \"Message Type\",       \"type\": \"string\",       \"displayType\": \"radio\",       \"value\": \"1\",       \"options\": [         {           \"key\": \"1\",           \"label\": \"App Push\"         },         {           \"key\": \"0\",           \"label\": \"Notification\"         },         {           \"key\": \"2\",           \"label\": \"All\"         }       ]     },     {       \"name\": \"campaignType\",       \"label\": \"Push Type\",       \"type\": \"string\",       \"displayType\": \"dropdown\",       \"value\": \"common\",       \"options\": [         {           \"key\": \"common\",           \"label\": \"common\"         },         {           \"key\": \"campaign\",           \"label\": \"campaign\"         }       ]     },     {       \"name\": \"agentType\",       \"label\": \"Agent Type\",       \"type\": \"string\",       \"displayType\": \"radio\",       \"value\": \"0\",       \"options\": [         {           \"key\": \"0\",           \"label\": \"All\"         },         {           \"key\": \"1\",           \"label\": \"Android\"         },         {           \"key\": \"2\",           \"label\": \"IOS\"         }       ]     },     {       \"name\": \"appVersionRequired\",       \"label\": \"Agent Version Required\",       \"type\": \"string\",       \"displayType\": \"dropdown\",       \"value\": \"gte\",       \"options\": [         {           \"key\": \"gte\",           \"label\": \">=\"         },         {           \"key\": \"le\",           \"label\": \"<\"         },         {           \"key\": \"e\",           \"label\": \"=\"         }       ]     },     {       \"name\": \"agentVersion\",       \"label\": \"Agent Version\",       \"type\": \"string\",       \"displayType\": \"dropdown\",       \"value\": \"11\",       \"options\": [         {           \"key\": \"11\",           \"label\": \"1.1\"         },         {           \"key\": \"10\",           \"label\": \"1.0\"         },         {           \"key\": \"12\",           \"label\": \"1.2\"         },         {           \"key\": \"13\",           \"label\": \"1.3\"         },         {           \"key\": \"14\",           \"label\": \"1.4\"         },         {           \"key\": \"15\",           \"label\": \"1.5\"         }       ]     },     {       \"name\": \"deepLink\",       \"label\": \"Deep Link\",       \"type\": \"string\",       \"displayType\": \"input\",       \"value\": \"\"     }   ] }"

        def parsedPluginMeta = new JsonSlurper().parseText(str) as Map
        def versions = versions(parsedPluginMeta.ui)

        println("versions: ${versions}")
        println("filterVersions: ${filterVersions(">=", "11", versions)}")
        println("filterVersions: ${filterVersions("=", "13", versions)}")
        println("filterVersions: ${filterVersions("<", "14", versions)}")
    }

    /**
     * 版本过滤
     * @param operator
     * @param compareVersion
     * @param versions
     * @return
     */
    def filterVersions(operator, compareVersion, versions) {
        def filterResult = []
        versions.each { version ->
            if (operator) {
                switch (operator) {
                    case ">=":
                        if (compareAppVersion(version, compareVersion) >= 0)
                            filterResult << version
                        break;
                    case "=":
                        if (compareAppVersion(version, compareVersion) == 0)
                            filterResult << version
                        break
                    case "<":
                        if (compareAppVersion(version, compareVersion) < 0)
                            filterResult << version
                        break;
                    default:
                        filterResult << version
                }
            } else {
                filterResult << version
            }
        }
        log.info("filterResult(${operator} ${compareVersion}) ${filterResult}")

        return filterResult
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

        return diff
    }
}
