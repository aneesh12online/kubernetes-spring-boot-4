package dev.shopkube.lab;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.boot.availability.AvailabilityChangeEvent;
import org.springframework.boot.availability.LivenessState;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class LabController {

    private static final int MB = 1024 * 1024;

    private final ApplicationContext context;
    private final List<Object> hoard = new CopyOnWriteArrayList<>();

    public LabController(ApplicationContext context) {
        this.context = context;
    }

    /** What the JVM believes about the container it runs in. */
    @GetMapping("/info")
    Map<String, Object> info() throws Exception {
        var runtime = Runtime.getRuntime();
        return Map.of("pod", InetAddress.getLocalHost().getHostName(),
                "java", Runtime.version().toString(),
                "processors", runtime.availableProcessors(),
                "maxHeapMb", runtime.maxMemory() / MB,
                "gc", ManagementFactory.getGarbageCollectorMXBeans().stream()
                        .map(GarbageCollectorMXBean::getName).toList());
    }

    /** A slow request, to watch what a rolling update does to it. */
    @GetMapping("/work")
    Map<String, Object> work(@RequestParam(defaultValue = "1000") long ms) throws Exception {
        Thread.sleep(ms);
        return Map.of("pod", InetAddress.getLocalHost().getHostName(), "workedMs", ms);
    }

    /** Burns one CPU, to trigger throttling and autoscaling. */
    @GetMapping("/cpu")
    Map<String, Object> cpu(@RequestParam(defaultValue = "100") long ms) {
        long end = System.nanoTime() + ms * 1_000_000;
        double x = 0;
        while (System.nanoTime() < end) {
            x += Math.sqrt(x + 1);
        }
        return Map.of("burnedMs", ms, "result", x);
    }

    @PostMapping("/memory/heap")
    Map<String, Object> heap(@RequestParam int mb) {
        for (int i = 0; i < mb; i++) {
            hoard.add(new byte[MB]);
        }
        return Map.of("hoardedMb", hoard.size());
    }

    /** Native memory: outside the heap, but inside the container limit. */
    @PostMapping("/memory/direct")
    Map<String, Object> direct(@RequestParam int mb) {
        for (int i = 0; i < mb; i++) {
            var buffer = ByteBuffer.allocateDirect(MB);
            while (buffer.hasRemaining()) {
                buffer.put((byte) 1);
            }
            hoard.add(buffer);
        }
        return Map.of("hoardedMb", hoard.size());
    }

    @PostMapping("/state/broken")
    void broken() {
        AvailabilityChangeEvent.publish(context, LivenessState.BROKEN);
    }

    @PostMapping("/state/refuse")
    void refuse() {
        AvailabilityChangeEvent.publish(context, ReadinessState.REFUSING_TRAFFIC);
    }

    @PostMapping("/state/accept")
    void accept() {
        AvailabilityChangeEvent.publish(context, ReadinessState.ACCEPTING_TRAFFIC);
    }
}
