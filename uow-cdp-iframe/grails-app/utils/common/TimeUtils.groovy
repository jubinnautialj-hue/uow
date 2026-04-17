package common

import org.joda.time.DateTime

class TimeUtils {

    def static format(int hours, String string) {
        if (!hours || !string) {
            return
        }
        return DateTime.now().plusHours(hours).toString(string)
    }
}
