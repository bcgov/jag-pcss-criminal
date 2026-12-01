package ca.bc.gov.open.pcsscriminalapplication.observability;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.boot.health.contributor.Status;
import org.springframework.http.HttpStatus;

class MainPortHealthControllerTest {
    @Test
    void returnsServiceUnavailableWhenHealthEndpointIsUnavailable() {
        var response = new MainPortHealthController(Optional.empty()).health();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody()).containsEntry("status", "UNKNOWN");
    }

    @Test
    void returnsOkForUpHealth() {
        var response = new MainPortHealthController(() -> Status.UP).health();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("status", "UP");
    }

    @Test
    void returnsServiceUnavailableForNonUpHealth() {
        var response = new MainPortHealthController(() -> Status.DOWN).health();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody()).containsEntry("status", "DOWN");
    }
}
