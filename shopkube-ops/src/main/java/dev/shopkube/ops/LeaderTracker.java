package dev.shopkube.ops;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.cloud.kubernetes.commons.leader.election.events.StartLeadingEvent;
import org.springframework.cloud.kubernetes.commons.leader.election.events.StopLeadingEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class LeaderTracker {

    private static final Logger log = LoggerFactory.getLogger(LeaderTracker.class);

    private volatile boolean leader;

    @EventListener
    void started(StartLeadingEvent event) {
        leader = true;
        log.info("This pod is now the leader");
    }

    @EventListener
    void stopped(StopLeadingEvent event) {
        leader = false;
        log.info("This pod is no longer the leader");
    }

    public boolean isLeader() {
        return leader;
    }
}
