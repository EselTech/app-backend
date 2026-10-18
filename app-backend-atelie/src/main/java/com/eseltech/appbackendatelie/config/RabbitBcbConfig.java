package com.eseltech.appbackendatelie.config;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class RabbitBcbConfig {
    @Bean Queue bcbRequestQueue(@Value("${bcb.rabbit.queue:bcb.impostos.consultar}") String name) { return new Queue(name, true); }
    @Bean RabbitTemplate bcbRabbitTemplate(ConnectionFactory factory, @Value("${bcb.rabbit.timeout-ms:15000}") long timeout) {
        var template = new RabbitTemplate(factory); template.setReplyTimeout(timeout); return template;
    }
}
