package renault.group.garage_management.infrastructure.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import renault.group.garage_management.domain.event.VehicleCreatedEvent;
import renault.group.garage_management.domain.port.out.VehicleEventPublisher;

import static renault.group.garage_management.constants.ConstantUtils.VEHICLE_EXCHANGE;
import static renault.group.garage_management.constants.ConstantUtils.VEHICLE_CREATED_ROUTING_KEY;

@Component
public class VehicleEventPublisherAdapter implements VehicleEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(VehicleEventPublisherAdapter.class);

    private final RabbitTemplate rabbitTemplate;

    public VehicleEventPublisherAdapter(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publish(VehicleCreatedEvent event) {
        log.info("Publication de l'événement vers RabbitMQ: {}", event);

        rabbitTemplate.convertAndSend(
                VEHICLE_EXCHANGE,
                VEHICLE_CREATED_ROUTING_KEY,
                event
        );

        log.info("Événement publié avec succès - VehicleId: {}", event.getVehicleId());
    }
}
