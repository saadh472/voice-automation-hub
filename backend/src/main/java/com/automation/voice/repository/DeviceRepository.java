package com.automation.voice.repository;

import com.automation.voice.model.Device;
import com.automation.voice.model.DeviceType;
import com.automation.voice.model.DoorLock;
import com.automation.voice.model.Fan;
import com.automation.voice.model.Light;
import com.automation.voice.model.Thermostat;
import com.automation.voice.visitor.DeviceStateVisitor;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Part of the <b>Shared Repository</b>: the house configuration and the live state of every device.
 * The parser reads it to resolve names and rooms, the interpreter to validate, the service to
 * execute, and the controllers to report state.
 *
 * <p>The set of devices is fixed after construction. Each device's state is protected by the
 * device's own monitor, which {@code CommandService} also holds while executing.
 */
@Repository
public class DeviceRepository {

    private final Map<String, Device> devices;

    public DeviceRepository() {
        Map<String, Device> map = new LinkedHashMap<>();
        for (Device device : List.of(
                new Light("living room light", "living room"),
                new Light("bedroom light", "bedroom"),
                new Light("kitchen light", "kitchen"),
                new Thermostat("thermostat"),
                new Fan("fan"),
                new DoorLock("door lock"))) {
            map.put(device.getName(), device);
        }
        this.devices = Collections.unmodifiableMap(map);
    }

    public List<Device> findAll() {
        return List.copyOf(devices.values());
    }

    public Optional<Device> findByName(String name) {
        if (name == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(devices.get(name.trim().toLowerCase(Locale.ROOT)));
    }

    public List<Device> findByType(DeviceType type) {
        return devices.values().stream().filter(d -> d.getType() == type).collect(Collectors.toList());
    }

    public List<Device> findByTypeAndRoom(DeviceType type, String room) {
        return devices.values().stream()
                .filter(d -> d.getType() == type && Objects.equals(d.getRoom(), room))
                .collect(Collectors.toList());
    }

    /** Rooms that have at least one device, e.g. "living room", "bedroom", "kitchen". */
    public Set<String> rooms() {
        return devices.values().stream()
                .map(Device::getRoom)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public int count() {
        return devices.size();
    }

    /** A consistent snapshot of one device's state. */
    public Map<String, Object> snapshot(Device device) {
        synchronized (device) {
            return device.accept(new DeviceStateVisitor());
        }
    }
}
