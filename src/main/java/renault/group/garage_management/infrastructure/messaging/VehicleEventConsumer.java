package renault.group.garage_management.infrastructure.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import renault.group.garage_management.domain.event.VehicleCreatedEvent;
import renault.group.garage_management.infrastructure.config.RabbitMQConfig;

@Component
public class VehicleEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(VehicleEventConsumer.class);

    @RabbitListener(queues = RabbitMQConfig.VEHICLE_CREATED_QUEUE)
    public void handleVehicleCreated(VehicleCreatedEvent event) {
        log.info("Réception de l'événement depuis RabbitMQ: {}", event);
        processVehicleCreation(event);
    }

    private void processVehicleCreation(VehicleCreatedEvent event) {
        log.info("Traitement du véhicule créé - ID: {}, Marque: {}, Modèle: {}",
                event.getVehicleId(),
                event.getBrand(),
                event.getModel());
    }
}
