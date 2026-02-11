package renault.group.garage_management.domain.port.out;

import renault.group.garage_management.domain.event.VehicleCreatedEvent;

public interface VehicleEventPublisher {

    void publish(VehicleCreatedEvent event);
}

