package template

import org.apache.commons.lang3.StringUtils

/**
 * Created by cc on 2019-12-27.
 */
class ParamsHandler {

    static handleTemplate(String template, dataModel) {
        if (!template) return template
        (template =~ /\$\{[^}]+!"[\s\S]*?"}/).each { match ->
            def placeholder = match.toString()
            def key = placeholder.substring(2, placeholder.indexOf('!'))
            def value = placeholder.substring(placeholder.indexOf('!') + 2, placeholder.length() - 2)
            template = StringUtils.replace(template, placeholder, dataModel?."${key}" ? (dataModel?."${key}" as String) : value)
        }
        return template
    }

    static handleMap(Map<String, String> info, dataModel) {
        if (!info) return info
        return info.collectEntries { k, v ->
            [k, handleTemplate(v, dataModel)]
        }
    }

    static hasParam(template) {
        if (!template) return false
        if (template instanceof String) {
            return (template =~ /\$\{[^}]+!"[\s\S]*?"}/).size() > 0
        } else if (template instanceof Map) {
            return template.any { k, v -> v && hasParam(v) }
        } else {
            return hasParam(template as String)
        }
    }

    static handleLink(String template) {
        if (!template) return "?"
        if (template.indexOf("?") > -1) {
            return "&"
        } else {
            return "?"
        }
    }
}
