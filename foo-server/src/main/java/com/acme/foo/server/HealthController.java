package com.acme.foo.server;

import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Produces;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.rules.SecurityRule;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.inject.Singleton;

@Singleton
@Controller
public class HealthController {

    private volatile boolean ready = false;

    public HealthController() {
    }

    void ready() {
        ready = true;
    }

    @Get(uri = "readiness")
    @Produces({"text/plain"})
    @Operation(method = "GET", tags = {"Misc"}, operationId = "readiness")
    @Secured(SecurityRule.IS_ANONYMOUS)
    public HttpResponse<String> readiness() {
        return ready ? HttpResponse.ok("OK") : HttpResponse.status(HttpStatus.SERVICE_UNAVAILABLE).body("Starting up...");
    }

    @Get(uri = "healthcheck")
    @Produces({"text/plain"})
    @Operation(method = "GET", tags = {"Misc"}, operationId = "healthcheck")
    @Secured(SecurityRule.IS_ANONYMOUS)
    public HttpResponse<String> healthcheck() {
        if (!ready) {
            return HttpResponse.status(HttpStatus.SERVICE_UNAVAILABLE).body("Starting up...");
        }
        // TODO: Start returning 503 during graceful shutdown...
        return HttpResponse.ok("OK");
    }

    @Get(uri = "liveness")
    @Produces({"text/plain"})
    @Operation(method = "GET", tags = {"Misc"}, operationId = "liveness")
    @Secured(SecurityRule.IS_ANONYMOUS)
    public String liveness() {
        return "OK";
    }
}
