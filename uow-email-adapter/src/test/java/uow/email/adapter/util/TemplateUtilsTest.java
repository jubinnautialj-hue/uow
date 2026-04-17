package uow.email.adapter.util;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @Author jitao
 * @create 2021/12/30 16:29
 */
class TemplateUtilsTest {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Test
    @Disabled
    void render1() {
        String templateContent = "你好，${name!\"小可爱\"}";
        Map<String, Object> model = new HashMap<>();
        model.put("name", "大灰狼");

        Optional<String> opt = TemplateUtils.render(templateContent, model);

        System.out.println(opt.orElse("error"));
    }

    @Test
    void render2() throws Exception {
        String templateContent = "${name}这是一个${id}测试数据展示，测试链接<a class=\"cl-link-tracked\" data-cl-event=\"c_aaa_test\" data-cl-function=\"updateTrackProps\" data-cl-id=\"surle1642650634833849\" data-cl-name=\"aaa_test\" data-cl-system-click=\"true\" data-cl-tag=\"测试内容标签\" href=\"${surle1642650634833849!'https://uowint-host.lingyue-digital.com/page/1032079986/690ef86f7a7b4537b3f3dd59fb8308eb?cl_sr=邮件&cl_ctnm=测试营销类'}";
        Map<String, Object> model = new HashMap<>();
        model.put("surle1642650634833849", "https://uowint-t.lingyue-digital.com/9bRVldw");
        model.put("_audienceId", "jitao81@163.com");
        model.put("id", 1155772535011489792L);
//        model.put("name", "1");

        System.out.println(model);
        System.out.println(processModel(model));

        Optional<String> opt = TemplateUtils.render(templateContent, processModel(model));
        System.out.println(opt.orElse("error"));
    }

    @SuppressWarnings("unchecked")
    Map<String, Object> processModel(Map<String, Object> model) {
        if (model == null || model.isEmpty()) {
            return model;
        }

        Map<String, Object> newMap = new HashMap<>();

        model.forEach((rootKey, value) -> {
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
        });

        return newMap;
    }
}