package common

import groovy.util.logging.Slf4j

@Slf4j
class M2ApiTokenRefreshJob {

	def m2ApiTokenCacheService

	static triggers = {
        simple name:"M2ApiTokenRefreshJob", startDelay: 2000 , repeatInterval: 43200000 //refresh every 12hour
    }

    def execute(){
    	m2ApiTokenCacheService.refreshAll()
    }

}