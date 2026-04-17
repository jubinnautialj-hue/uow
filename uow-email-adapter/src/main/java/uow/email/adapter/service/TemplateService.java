package uow.email.adapter.service;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import org.apache.commons.text.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uow.email.adapter.domain.UeaTemplate;
import uow.email.adapter.repository.EaTemplateRepository;
import uow.email.adapter.util.NumberUtils;
import uow.email.adapter.util.StringUtils;

import java.time.Duration;
import java.util.Optional;

@Service
public class TemplateService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final EaTemplateRepository templateRepository;
    private final LoadingCache<String, UeaTemplate> templateCache = Caffeine.newBuilder()
            .maximumSize(500)
            .expireAfterWrite(Duration.ofMinutes(10))
            .build(this::loadTemplate);

    public TemplateService(EaTemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    public boolean exists(int tenantId, long templateId) {
        return templateRepository.existsByTenantIdAndTemplateId(tenantId, templateId);
    }

    public Optional<UeaTemplate> getFromDb(int tenantId, long templateId) {
        return templateRepository.findByTenantIdAndTemplateId(tenantId, templateId);
    }

    public Optional<UeaTemplate> getFromCache(int tenantId, long templateId) {
        return Optional.ofNullable(templateCache.get(cacheKey(tenantId, templateId)));
    }

    public void save(int tenantId,
                     long templateId,
                     String subject,
                     String templateContent,
                     String emailType,
                     String fromName,
                     String aliasName,
                     String replyTo) {
        // save to db
        Optional<UeaTemplate> opt = getFromDb(tenantId, templateId);

        UeaTemplate template = opt.orElseGet(() -> {
            UeaTemplate newTemplate = new UeaTemplate();
            newTemplate.setTenantId(tenantId);
            newTemplate.setTemplateId(templateId);

            return newTemplate;
        });

        template.setSubject(subject);
        template.setTemplateContent(StringEscapeUtils.unescapeHtml4(templateContent));
        template.setEmailType(emailType);
        template.setFromName(StringUtils.nullToEmpty(fromName));
        template.setAliasName(StringUtils.nullToEmpty(aliasName));
        template.setReplyTo(StringUtils.nullToEmpty(replyTo));

        templateRepository.save(template);

        logger.info("Template saved: {}", template);

        invalidateCache(tenantId, templateId);
    }

    private void invalidateCache(int tenantId, long templateId) {
        templateCache.invalidate(cacheKey(tenantId, templateId));
    }

    private UeaTemplate loadTemplate(String key) {
        if (StringUtils.isNullOrEmpty(key)) {
            return null;
        }

        String[] parts = key.split("@", -1);
        if (parts.length != 2) {
            return null;
        }

        int tenantId = NumberUtils.toInt(parts[1], 0);
        long templateId = NumberUtils.toLong(parts[0], 0);

        return getFromDb(tenantId, templateId).orElse(null);
    }

    private String cacheKey(int tenantId, long templateId) {
        return String.format("%d@%d", templateId, tenantId);
    }
}
