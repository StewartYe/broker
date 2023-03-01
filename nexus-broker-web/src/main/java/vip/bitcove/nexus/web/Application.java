package vip.bitcove.nexus.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import vip.bitcove.nexus.dao.PersistenceCompatibleHandler;

@SpringBootApplication
public class Application {

    public static void main(String... args) throws Exception {
        PersistenceCompatibleHandler.annotateMappers("vip.bitcove.nexus.dao.repository.ClearingResultRepository");
        PersistenceCompatibleHandler.annotateMappers("vip.bitcove.nexus.dao.repository.SequenceRepository");
        PersistenceCompatibleHandler.annotateMappers("vip.bitcove.nexus.dao.repository.PersistentOrderRepository");
        PersistenceCompatibleHandler.annotateMappers("vip.bitcove.nexus.dao.repository.StickRepository");
        PersistenceCompatibleHandler.annotateMappers("vip.bitcove.nexus.dao.repository.OpenApiSecretRepository");
        PersistenceCompatibleHandler.annotateMappers("vip.bitcove.nexus.dao.repository.InviterRepository");
        SpringApplication.run(Application.class, args);
    }
}
