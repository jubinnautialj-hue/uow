package uow.voc.util.urt;

import org.springframework.http.HttpStatus;
import org.springframework.web.client.DefaultResponseErrorHandler;

/**
 * @Author jitao
 * @create 2022/3/16 18:39
 */
public class CustomResponseErrorHandler extends DefaultResponseErrorHandler {

    @Override
    protected boolean hasError(HttpStatus statusCode) {
        return false;
    }
}
