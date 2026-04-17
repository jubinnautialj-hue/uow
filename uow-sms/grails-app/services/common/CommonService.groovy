package common

import constants.ErrorCode
import freemarker.cache.StringTemplateLoader
import freemarker.template.Configuration

class CommonService {

    def validateData(data, requiredKeys) {
        def lackKey

        requiredKeys.any {
            if (!data."$it") {
                lackKey = it
                return true
            }
        }
        if (lackKey) {
            return RespUtils.errMsg(ErrorCode.MISSING_FIELD, "$lackKey not found!")
        }
        return [code: "SUCCESS"]
    }

    def getFMTemplate(templateText) {
        Configuration cfg = new Configuration(Configuration.VERSION_2_3_23)
        StringTemplateLoader stringLoader = new StringTemplateLoader()
        stringLoader.putTemplate("template", templateText)
        cfg.setTemplateLoader(stringLoader)
        cfg.setDefaultEncoding("UTF-8")
        def template = cfg.getTemplate("template")
        return template
    }

    def formatMessage(fmTemplate, ctx) {
        Writer writer = new StringWriter()
        fmTemplate.process(ctx, writer)
        return writer.toString()
    }

}
