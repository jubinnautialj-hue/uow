package common

class CheckUtils {

    static checkRequiredFields(requiredFields, data) {
        def lackFields = []
        requiredFields.each { field ->
            if (!data."$field") {
                lackFields << field
            }
        }
        return lackFields
    }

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
