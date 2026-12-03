package com.crm.gym;

import com.crm.gym.web.config.GymWebAppInitializer;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;

public final class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);
    private static final int DEFAULT_PORT = 8080;

    private Main() {
    }

    public static void main(String[] args) throws LifecycleException {
        int port = Integer.getInteger("server.port", DEFAULT_PORT);
        String baseDir = createBaseDir();

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(baseDir);
        tomcat.setPort(port);
        tomcat.getConnector();
        Context context = tomcat.addContext("", baseDir);
        context.setParentClassLoader(Main.class.getClassLoader());
        context.addServletContainerInitializer(
                (classes, servletContext) -> new GymWebAppInitializer().onStartup(servletContext), null);

        tomcat.start();
        log.info("Gym CRM REST API started on port {}. Swagger UI: http://localhost:{}/swagger-ui/index.html",
                port, port);
        tomcat.getServer().await();
    }

    private static String createBaseDir() {
        try {
            return Files.createTempDirectory("gym-crm-tomcat").toAbsolutePath().toString();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create the Tomcat base directory", e);
        }
    }
}
