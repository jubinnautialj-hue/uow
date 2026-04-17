package uow.voc.service.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import uow.voc.util.TimeUtils;

import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;

public class EventCreateTest {
    @Test
    void create() {
        ObjectMapper objectMapper = new ObjectMapper();
        String message = "{\"MESSAGEID\":\"a7ee169efcc54c0d9cd1bd1889e1cf8e\",\"customerId\":\"1139116770829895680\",\"event\":\"event\",\"id\":2,\"name\":\"赵\",\"smsdate1\":\"_now()\",\"smsdate2\":\"2021-12-29 14:16:22\",\"smsdate3\":1654573199009,\"requestId\":\"503b5d17ad6a4eb58f37b2220818e55a\",\"transferTime\":\"2022-06-07 10:28:50\"}";
        Optional<Map<String, Object>> optional = null;
        try {
            optional = Optional.of(objectMapper.readValue(message, Map.class));
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        Map<String, Object> request = optional.get();
        System.out.println("requsert1:" + request);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        request.keySet().stream()
                .filter(key -> "_now()".equals(request.get(key)))
                .forEach(key -> request.put(key, dtf.format(TimeUtils.cstNow())));
        System.out.println("requsert2:" + request);

        /*if (request.get("_date") != null) {
            List dates = (List) request.get("_date");
            System.out.println(dates);

            dates.forEach(date -> {
                System.out.println(date);
                System.out.println(request.get(date));
                System.out.println(request.get(date).getClass());
                System.out.println(request.get(date) instanceof Date);
                System.out.println(request.get(date) instanceof String);
                System.out.println(request.get(date) instanceof Number);
                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
                if (request.get(date) instanceof Date || request.get(date) instanceof Number) {
//                    request.setStartDate(LocalDateTime.parse(dtf.format(TimeUtils.cstNow()), dtf));
                    System.out.println(sdf.format(request.get(date)));

                }
            });
        }*/
    }
}
