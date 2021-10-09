package vip.bitcove.nexus.web.config;


import org.jasypt.encryption.StringEncryptor;
import org.jasypt.encryption.pbe.StandardPBEStringEncryptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;
import vip.bitcove.nexus.web.component.SingletonWebsocketConfigurator;

@EnableAsync(proxyTargetClass = true)
@ComponentScan("vip.bitcove.nexus")
@EnableAutoConfiguration
@EnableScheduling
@Configuration
public class ContextConfig implements HealthIndicator {

    @Value("${enc.password}")
    String password;

    @Bean("jasyptStringEncryptor")
    public StringEncryptor encryptor() {
        StandardPBEStringEncryptor encryptor = new StandardPBEStringEncryptor();
        encryptor.setPassword(password);
        return encryptor;
    }

    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }

    @Bean
    public SingletonWebsocketConfigurator singletonWebsocketConfigurator() {
        return new SingletonWebsocketConfigurator();
    }

    @Override
    public Health health() {
        return Health.up().build();
    }
}
