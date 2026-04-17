package sms


import com.google.common.collect.Queues
import groovy.util.logging.Slf4j
import org.springframework.beans.factory.annotation.Value

import java.util.concurrent.Executors
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.regex.Matcher
import java.util.regex.Pattern

/**
 * 缓存批量短信。
 */
@Slf4j
class MessageBufferService {

    @Value('${message.buffer.size:1000}')
    Integer bufferSize

    @Value('${message.buffer.pollTimeout:10}')
    Integer pollTimeout

    static def executors = Executors.newFixedThreadPool(1)

    def templateService
    def rabbitMQService

    static def messageQueue = new LinkedBlockingQueue()

    def add(message) {
        messageQueue.put(message)
    }

    def start() {
        executors.submit(new Runnable() {
            @Override
            void run() {
                while (true) {
                    def messages = []
                    // 阻塞直到从队列中取得bufferSize条短信或者已经过pollTimeout秒。
                    Queues.drain(messageQueue, messages, bufferSize, pollTimeout, TimeUnit.SECONDS)
                    if (messages) {
                        // 如果取到了短信，发送给RabbitMQ。
                        groupSendByCode(messages)
                    }
                }
            }
        })
    }

    /**
     * 判断短信模板内容中是否包含变量。
     * @param text
     * @return
     */
    private def personalized(text) {
        Pattern pattern = Pattern.compile("\\{(.+?)[@|!](.+?)\\}")
        Matcher matcher = pattern.matcher(text as String)
        return matcher.find()
    }

    /**
     * 把要发送的批量短信内容发送到RabbitMQ。
     * @param messages
     * @return
     */
    private def groupSendByCode(messages) {
        // 应对同时发送多个模板的情况，按照模板分组，保证每一组消息中都是同一个模板的短信内容。
        def map = messages.groupBy { it.templateCode }
        map.each { code, values ->
            def batchId = values[0]?.batchId
            def smsTemplate = templateService.findTemplateByCode(code)

            // 验证码不可以群发。
            if (smsTemplate.type.equals("verifyCode")) {
                log.error("verifyCode not support batch send, templateCode:${code}, batchId:${batchId}")
            } else {
                def templateText = smsTemplate.text

                def personalized = personalized(templateText)

                // 保证相同模板的一组消息中包含的号码不超过上限。
                values.collate(1000).each { list ->
                    def data = [batchId     : batchId,
                                templateCode: code,
                                templateText: templateText,
                                personalized: personalized,
                                data        : list]
                    rabbitMQService.sendMessageToConsumer("bmwsms-batch-exchange", "sms_batch_key", data)
                }
            }
        }
    }

    /**
     * 在服务被关闭前被调用，把内存中缓存的短信内容全部发送给RabbitMQ，防止关闭服务导致的数据丢失。
     * @return
     */
    def flush() {
        def messages = []
        def count = messageQueue.drainTo(messages)
        log.info("flush $count messages before shutdown.")
        if (messages) {
            groupSendByCode(messages)
        }
    }

}
