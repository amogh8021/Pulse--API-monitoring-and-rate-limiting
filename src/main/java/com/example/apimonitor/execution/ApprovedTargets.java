package com.example.apimonitor.execution;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ApprovedTargets {

    private final Map<String, URI> targets;

    public ApprovedTargets(@Value("${app.approved-targets}") String configuredTargets) {
        Map<String, URI> parsedTargets = new HashMap<>();
        for (String configuredTarget : configuredTargets.split(",")) {
            String target = configuredTarget.strip();
            if (target.isEmpty()) {
                continue;
            }
            URI uri = URI.create(target);
            if (!("https".equals(uri.getScheme()) || "http".equals(uri.getScheme()))
                    || uri.getHost() == null || uri.getRawUserInfo() != null
                    || uri.getRawFragment() != null || uri.getRawQuery() != null) {
                throw new IllegalArgumentException("APPROVED_TARGETS must contain absolute HTTP URLs without credentials, queries or fragments");
            }
            parsedTargets.put(target, uri);
        }
        targets = Map.copyOf(parsedTargets);
    }

    public URI requireApproved(String url) {
        URI target = targets.get(url);
        if (target == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "URL is not an approved monitoring target");
        }
        return target;
    }
}
