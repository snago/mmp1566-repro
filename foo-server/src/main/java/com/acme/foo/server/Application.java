package com.acme.foo.server;

import io.micronaut.context.ApplicationContext;
import io.micronaut.context.ApplicationContextBuilder;
import io.micronaut.context.ApplicationContextConfigurer;
import io.micronaut.context.annotation.ContextConfigurer;
import io.micronaut.core.optim.StaticOptimizations;
import io.micronaut.core.type.Argument;
import io.micronaut.runtime.Micronaut;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;

@OpenAPIDefinition(
        info = @Info(
                title = "Foo",
                version = "${api.version}",
                summary = "HTTP API for the Foo service."
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "Local development")
        }
)
public class Application {

    public static void main(String[] args) {
        StaticOptimizations.cacheEnvironment();
        //noinspection resource
        ApplicationContext context = Micronaut.build(args).start();

        // Mark as ready so /readiness endpoint start returning 200 OK
        context.findBean(Argument.of(HealthController.class)).ifPresent(HealthController::ready);
    }

    @SuppressWarnings("unused")
    @ContextConfigurer
    public static class FooConfigurer implements ApplicationContextConfigurer {
        @Override
        public void configure(ApplicationContextBuilder context) {
            context.banner(false)
                   .mainClass(Application.class)
                   .eagerInitConfiguration(true)
                   .eagerInitSingletons(true);
        }
    }
}
