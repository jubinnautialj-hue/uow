package uow.email.adapter.util;

import freemarker.cache.StringTemplateLoader;
import freemarker.core.Environment;
import freemarker.core.InvalidReferenceException;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.StringWriter;
import java.io.Writer;
import java.util.Map;
import java.util.Optional;

public final class TemplateUtils {
    private static final Logger logger = LoggerFactory.getLogger(TemplateUtils.class);
    private static final CustomizedTemplateExceptionHandler templateExceptionHandler = new CustomizedTemplateExceptionHandler();

    private TemplateUtils() {
    }

    public static Optional<String> render(String templateContent, Map<String, Object> model) {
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
}
