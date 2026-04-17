import common.AccessTokenCacheService
import groovy.util.logging.Slf4j

@Slf4j
class TokenCreateAndRefreshJob {

    AccessTokenCacheService accessTokenCacheService

    static triggers = {
        simple name: "TokenCreateAndRefreshJob", startDelay: 2000, repeatInterval: 6000000 //refresh every 6000s
    }

    def execute() {
        accessTokenCacheService.refreshAll()
    }

}