package ca.bc.gov.open.pcsscriminalapplication.observability;

import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.health.actuate.endpoint.HealthEndpoint;
import org.springframework.boot.health.contributor.Status;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MainPortHealthController {
    // null when the health endpoint is not available
    private final Supplier<Status> statusSupplier;

    @Autowired
    public MainPortHealthController(Optional<HealthEndpoint> healthEndpoint) {
        this(
            healthEndpoint
                .<Supplier<Status>>map(endpoint -> () -> endpoint.health().getStatus())
                .orElse(null));
    }

    // Lets tests supply a status without constructing Boot's (sealed) HealthDescriptor types.
    MainPortHealthController(Supplier<Status> statusSupplier) {
        this.statusSupplier = statusSupplier;
    }

    @GetMapping("/actuator/health")
    public ResponseEntity<Map<String, String>> health() {
        if (statusSupplier == null) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("status", Status.UNKNOWN.getCode()));
        }
        Status status = statusSupplier.get();
        HttpStatus httpStatus =
                Status.UP.equals(status) ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(httpStatus).body(Map.of("status", status.getCode()));
    }
}
