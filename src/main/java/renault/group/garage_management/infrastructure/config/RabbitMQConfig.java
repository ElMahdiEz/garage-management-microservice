package renault.group.garage_management.infrastructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String VEHICLE_EXCHANGE = "vehicle.exchange";
    public static final String VEHICLE_CREATED_QUEUE = "vehicle.created.queue";
    public static final String VEHICLE_CREATED_ROUTING_KEY = "vehicle.created";

    @Bean
    public TopicExchange vehicleExchange() {
        return new TopicExchange(VEHICLE_EXCHANGE);
    }

    @Bean
    public Queue vehicleCreatedQueue() {
        return new Queue(VEHICLE_CREATED_QUEUE, true);
    }

    @Bean
    public Binding vehicleCreatedBinding(Queue vehicleCreatedQueue, TopicExchange vehicleExchange) {
        return BindingBuilder
                .bind(vehicleCreatedQueue)
                .to(vehicleExchange)
                .with(VEHICLE_CREATED_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}

