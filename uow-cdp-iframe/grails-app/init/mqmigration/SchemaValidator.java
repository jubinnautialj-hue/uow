package mqmigration;

import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Created by cc on 2020/5/20.
 */
@Component
public class SchemaValidator<T> {

    @Autowired
    Validator validator;

    public void validate(T[] array) throws Exception {
        for (T element : array) {
            Set<ConstraintViolation<T>> constraintViolations =
                    validator.validate(element);

            List<String> messageStack = new ArrayList<>();

            for (ConstraintViolation<T> constraintViolation : constraintViolations) {
                messageStack.add(String.format("'%s' %s", constraintViolation.getPropertyPath(), constraintViolation.getMessage()));
            }

            if (messageStack.size() > 0) {
                String message = messageStack.stream().collect(Collectors.joining("; "));
                throw new Exception(String.format("for %s , below errors detected: %s", new Gson().toJson(element), message));
            }
        }
    }

}
