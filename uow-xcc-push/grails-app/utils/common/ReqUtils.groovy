package common

import com.convertlab.errors.CommonErrors

import java.text.ParseException
import java.text.SimpleDateFormat

class ReqUtils {

    private static final def DEFAULT_ROWS = 10

    static def getReqParam(Map params, String paramName) {
        if (!params) return null
        if (!paramName) return null
        def value = params.get(paramName) ? params.get(paramName) : params.get(SmsUtils.underline2Camel(paramName))
        value ? value : params.get(SmsUtils.camel2Underline(paramName))
    }

    static def checkLong(def value) {
        try {
            return value != null ? Long.valueOf(String.valueOf(value).trim()) : null
        } catch (NumberFormatException ignored) {
            return null
        }
    }

    static def checkInteger(def value) {
        try {
            return value != null ? Integer.valueOf(String.valueOf(value).trim()) : null
        } catch (NumberFormatException ignored) {
            return null
        }
    }

    static def checkUtcDateStr(def dateStr) {
        try {
            return dateStr != null ? (new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'").parse(String.valueOf(dateStr).trim())) : null
        } catch (ParseException ignored) {
            return null
        }
    }

    static def checkMissingFields(def data, def fields) {
        if (!fields || !(fields instanceof List<String>)) {
            return null
        }
        def missingFields = []
        if (!(data instanceof Map)) {
            missingFields.addAll(fields)
        } else {
            (fields as List<String>).each {
                if (!data[it] && data[it] != 0 && data[it] != false) missingFields.add(it)
            }
        }
        if (missingFields.size() == 1) {
            return CommonErrors.MISSING_FIELD.errorObject("Missing field ${missingFields[0]}!")
        } else if (missingFields.size() > 1) {
            return CommonErrors.MISSING_FIELD.errorObject("Missing fields (${String.join(", ", missingFields)})!")
        } else {
            return null
        }
    }

    static def checkPageParams(Map params, Integer defaultRows = DEFAULT_ROWS) {
        defaultRows = (defaultRows && defaultRows > 0) ? defaultRows : DEFAULT_ROWS
        def rows = checkInteger(params?.rows)
        rows = (rows && rows > 0) ? rows : defaultRows
        def page = checkInteger(params?.page)
        page = (page && page > 0) ? page : 1
        def sidx = params?.sidx ? params.sidx : "id"

        def sord = 'asc'
        if (params?.sord == 'desc') {
            sord = 'desc'
        }

        def pageCondition = [:]
        pageCondition.max = rows
        pageCondition.offset = rows * (page - 1)
        pageCondition.sort = sidx
        pageCondition.order = sord
        return pageCondition
    }

    static def listMsg(List rows, Integer records = null, Integer rowsPerPage = DEFAULT_ROWS) {
        def msg = [:]
        msg.rows = rows
        if (records >= 0) {
            msg.records = records
            if (rowsPerPage > 0) {
                msg.total = (records / rowsPerPage + ((records % rowsPerPage) ? 1 : 0)) as Integer
            }
        }
        return msg
    }

    static enum SidxFmt {
        NULL,     // 使用请求参数原值
        CAMEL,    // 转为驼峰形式，适用 HQL
        UNDERLINE // 转为下划线形式，适用 SQL
    }
    static def errMsg(final int code, final String msg) {
        [errcode: code, errmsg: msg]
    }
}
