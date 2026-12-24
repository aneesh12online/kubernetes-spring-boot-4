package dev.shopkube.ops;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class OpsController {

    private final DiscoveryClient discovery;
    private final OpsProperties properties;
    private final LeaderTracker leader;

    public OpsController(DiscoveryClient discovery, OpsProperties properties, LeaderTracker leader) {
        this.discovery = discovery;
        this.properties = properties;
        this.leader = leader;
    }

    @GetMapping("/services")
    Map<String, List<String>> services() {
        var result = new TreeMap<String, List<String>>();
        for (String service : discovery.getServices()) {
            result.put(service, discovery.getInstances(service).stream()
                    .map(ServiceInstance::getUri).map(Object::toString).toList());
        }
        return result;
    }

    @GetMapping("/message")
    Map<String, Object> message() {
        return Map.of("message", properties.getMessage());
    }

    @GetMapping("/leader")
    Map<String, Object> leader() {
        return Map.of("leader", leader.isLeader());
    }
}
