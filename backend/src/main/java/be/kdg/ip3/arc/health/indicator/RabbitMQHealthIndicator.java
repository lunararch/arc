package be.kdg.ip3.arc.health.indicator;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component("customRabbitMQ")
public class RabbitMQHealthIndicator implements HealthIndicator {

    private final RabbitTemplate rabbitTemplate;

    public RabbitMQHealthIndicator(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public Health health() {
        try {
            var connectionFactory = rabbitTemplate.getConnectionFactory();
            var connection = connectionFactory.createConnection();
            
            if (connection.isOpen()) {
                connection.close();
                return Health.up()
                        .withDetail("rabbitmq", "connected")
                        .withDetail("host", connectionFactory.getHost())
                        .withDetail("port", connectionFactory.getPort())
                        .build();
            } else {
                return Health.down()
                        .withDetail("rabbitmq", "connection closed")
                        .build();
            }
        } catch (Exception e) {
            return Health.down()
                    .withDetail("rabbitmq", "connection failed")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
