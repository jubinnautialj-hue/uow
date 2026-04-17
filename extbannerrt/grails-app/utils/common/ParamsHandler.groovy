package common

class ParamsHandler {

   static handleLink(String template) {
        if (!template) return "?"
        if (template.indexOf("?") > -1) {
            return "&"
        } else {
            return "?"
        }
    }
}
