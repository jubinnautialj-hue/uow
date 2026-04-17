package common

class CheckUtils {

    static checkRequiredParams(requiredParams, params) {
        def lackParams = []
        requiredParams.each { param ->
            if (!params."$param") {
                lackParams << param
            }
        }
        return lackParams
    }

}
