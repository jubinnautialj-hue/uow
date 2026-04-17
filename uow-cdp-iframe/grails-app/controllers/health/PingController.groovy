package health

/**
 * Created by cc on 2020/5/20.
 */
class PingController {

    def pong() {
        log.info("iframe ping now...")
        render status: 200, text: 'pong'
    }
}
