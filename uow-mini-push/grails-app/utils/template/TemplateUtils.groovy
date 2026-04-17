package template

import common.NumberUtils
import freemarker.cache.StringTemplateLoader
import freemarker.core.Environment
import freemarker.core.InvalidReferenceException
import freemarker.template.Configuration
import freemarker.template.Template
import freemarker.template.TemplateException
import freemarker.template.TemplateExceptionHandler
import org.slf4j.Logger
import org.slf4j.LoggerFactory

class TemplateUtils {

    private static final Logger logger = LoggerFactory.getLogger(TemplateUtils.class);
    private static final CustomizedTemplateExceptionHandler templateExceptionHandler = new CustomizedTemplateExceptionHandler();

    private TemplateUtils() {
    }

    static Optional<String> render(String templateContent, Map<String, Object> model) {
        if (model == null) {
            return Optional.empty();
        }

        Configuration cfg = new Configuration(Configuration.VERSION_2_3_23);
        cfg.setTemplateExceptionHandler(templateExceptionHandler);
        cfg.setLogTemplateExceptions(false);
        StringTemplateLoader stringLoader = new StringTemplateLoader();
        stringLoader.putTemplate("t", templateContent);
        cfg.setTemplateLoader(stringLoader);
        cfg.setDefaultEncoding("UTF-8");
        Template template;
        try {
            template = cfg.getTemplate("t");
        } catch (Exception e) {
            logger.warn("Failed to load freemarker template: {}", e.getMessage());

            return Optional.empty();
        }

        Writer writer = new StringWriter();
        try {
            template.process(model, writer);
        } catch (Exception e) {
            logger.warn("Failed to render freemarker template: model={}, templateContent={}", model, templateContent, e);

            return Optional.empty();
        }

        return Optional.of(writer.toString());
    }

    static class CustomizedTemplateExceptionHandler implements TemplateExceptionHandler {
        private final Logger logger = LoggerFactory.getLogger(this.getClass());

        @Override
        public void handleTemplateException(TemplateException te, Environment env, Writer out) throws TemplateException {
            if (te instanceof InvalidReferenceException) {
                logger.warn("InvalidReferenceException: ", te);
            } else {
                throw te;
            }
        }
    }

    static Map<String, Object> processModel(Map<String, Object> model) {
        if (model == null || model.isEmpty()) {
            return model;
        }

        Map<String, Object> newMap = new HashMap<>();
        // 一些兼容性处理，预置可能为空又被引用的对象
        newMap.put("attr", new HashMap<String, Object>());
        newMap.put("event", new HashMap<String, Object>());

        model.each {
            def rootKey = it.key;
            def value = it.value;
            int index = rootKey.indexOf(".");
            if (index < 0) {
                newMap.put(rootKey, NumberUtils.strNumber(value));
                return;
            }

            if (index == 0) {
                logger.warn("Bad model key: {}", rootKey);

                return;
            }

            Map<String, Object> curMap = newMap;
            String curKey = rootKey;

            while (index > 0) {
                String key = curKey.substring(0, index);
                Object obj = curMap.getOrDefault(key, null);
                Map<String, Object> map;
                if (obj == null) {
                    map = new HashMap<>();
                    curMap.put(key, map);
                } else {
                    map = (Map<String, Object>) obj;
                }

                curMap = map;
                curKey = curKey.substring(index + 1);
                index = curKey.indexOf(".");
            }

            curMap.put(curKey, NumberUtils.strNumber(value));
        }
        return newMap;
    }
}
