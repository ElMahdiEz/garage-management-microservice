package renault.group.garage_management.domain.model;

import jakarta.persistence.*;

import java.time.DayOfWeek;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * JPA entity representing a garage.
 * <p>
 * Mapping: table {@code garages}. The maximum vehicle capacity is defined by
 * {@link #MAX_VEHICLE_CAPACITY} and is used in business validation when creating/updating vehicles.
 * <p>
 * Note: {@link #openingHours} is marked as {@code @Transient} (not persisted) in the current version.
 */
@Entity
@Table(name = "garages")
public class Garage {

    public static final int MAX_VEHICLE_CAPACITY = 50;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Embedded
    @Column(nullable = false)
    private Address address;

    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    private String email;

    @Transient
    @Column(nullable = false)
    private Map<DayOfWeek, List<OpeningTime>> openingHours;

    @OneToMany(mappedBy = "garage", fetch = FetchType.LAZY)
    private List<Vehicle> vehicles;

    public Garage() {
        this.openingHours = new HashMap<>();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Map<DayOfWeek, List<OpeningTime>> getOpeningHours() {
        return openingHours;
    }

    public void setOpeningHours(Map<DayOfWeek, List<OpeningTime>> openingHours) {
        this.openingHours = openingHours;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public void setVehicles(List<Vehicle> vehicles) {
        this.vehicles = vehicles;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Garage garage = (Garage) o;
        return Objects.equals(id, garage.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

