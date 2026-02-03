package com.aadarsh;

import com.aadarsh.health.TemplateHealthCheck;
import com.aadarsh.module.CoreModule;
import com.google.inject.Injector;
import in.vectorpro.dropwizard.swagger.SwaggerBundle;
import in.vectorpro.dropwizard.swagger.SwaggerBundleConfiguration;
import io.dropwizard.Application;
import io.dropwizard.configuration.EnvironmentVariableSubstitutor;
import io.dropwizard.configuration.SubstitutingSourceProvider;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;
import ru.vyarus.dropwizard.guice.GuiceBundle;

public class App extends Application<AppConfiguration> {

    private GuiceBundle guiceBundle;
    private Injector injector;

    public static void main(final String[] args) throws Exception {
        new App().run(args);
    }

    @Override
    public String getName() {
        return "Thor";
    }

    @Override
    public void initialize(final Bootstrap<AppConfiguration> bootstrap) {

        bootstrap.setConfigurationSourceProvider(
                new SubstitutingSourceProvider(
                        bootstrap.getConfigurationSourceProvider(),
                        new EnvironmentVariableSubstitutor(false)));

        guiceBundle = GuiceBundle.builder()
                .modules(new CoreModule())
                .enableAutoConfig(getClass().getPackage().getName())
                .build();

        bootstrap.addBundle(guiceBundle);
        bootstrap.addBundle(getSwaggerBundleConfiguration());

    }

    private SwaggerBundle<AppConfiguration> getSwaggerBundleConfiguration() {
        return new SwaggerBundle<AppConfiguration>() {
            @Override
            protected SwaggerBundleConfiguration getSwaggerBundleConfiguration(AppConfiguration configuration) {
                return configuration.getSwagger();
            }
        };
    }

    @Override
    public void run(final AppConfiguration configuration,
            final Environment environment) {

        injector = guiceBundle.getInjector();

        final TemplateHealthCheck healthCheck = new TemplateHealthCheck(configuration.getTemplate());
        environment.healthChecks().register("template", healthCheck);
    }

}
