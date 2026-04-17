package health

/**
 * Created by cc on 2020/5/20.
 */
class PingController {

    def pong() {
        log.info("dashbord ping now...")
        render status: 200, text: 'pong'
    }
}
