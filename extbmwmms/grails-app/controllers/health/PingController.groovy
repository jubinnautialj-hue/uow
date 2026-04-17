package health

class PingController {

    def pong() {
        log.info("mmsPing now...")
        render status : 200, text : "pong"
    }

}
