package dev.shopkube.ops;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Mutable on purpose: a reload rebinds this bean in place. */
@ConfigurationProperties("ops")
public class OpsProperties {

    private String message = "packaged";

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
