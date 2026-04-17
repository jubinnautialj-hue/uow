package uow.email.adapter;

import org.apache.commons.text.StringEscapeUtils;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import uow.email.adapter.config.Constants;
import uow.email.adapter.util.NumberUtils;
import uow.email.adapter.util.TimeUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author jitao
 * @create 2021/12/21 17:38
 */
public class TempTest {

    @Test
    @Disabled
    public void time() {
        long deltaMilli = 8 * 60 * 60 * 1000;
        String yy = "/Date(1643189092612+0800)/";
        String epochStr = yy
                .replace("/Date(", "")
                .replace("+0800)/", "");

        long epoch = NumberUtils.toLong(epochStr, 0);
        System.out.println(epoch);

        Instant instant = Instant.ofEpochMilli(epoch);
        System.out.println(TimeUtils.simpleStr(LocalDateTime.ofInstant(instant, TimeUtils.CST)));
        System.out.println(Instant.now().getEpochSecond() * 1000);
        System.out.println(instant);
        System.out.println(instant);

        instant = Instant.ofEpochMilli(epoch - deltaMilli);
        System.out.println(instant);

        String test = Constants.UNIQUE_MSG_ID_PREFIX + "abcde-12345-jqka";
        System.out.println(test.substring(0, test.lastIndexOf("-")));
        System.out.println(test.substring(Constants.UNIQUE_MSG_ID_PREFIX_LENGTH, test.lastIndexOf("-")));

        String html = StringEscapeUtils.unescapeHtml4("&#20320;&#22909;&#65292;&lt;span isprops=&quot;&quot;&gt;${name!&quot;&#23567;&#21487;&#29233;&quot;}&lt;/span&gt;&lt;br&gt;\n" +
                "&lt;br&gt;\n" +
                "&#20320;&#30340;&#37038;&#31665;&#22320;&#22336;&#26159;&#65306;&lt;span isprops=&quot;&quot;&gt;${email!&quot;&#19981;&#30693;&#36947;&#21703;&quot;}&lt;/span&gt;");
        System.out.println(html);
    }

    @Test
    public void temp() {
        String s = "";
        List<String> replyTo;
        String[] replyToArray = s.split(",", -1);
        if (replyToArray.length == 0) {
            replyTo = Collections.emptyList();
        } else {
            replyTo = Arrays.stream(replyToArray)
                    .map(String::trim)
                    .collect(Collectors.toList());
        }

        System.out.println(replyTo);
    }
}
