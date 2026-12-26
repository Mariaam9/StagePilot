package tn.iit.stages.config;


import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.iit.stages.service.InitialisationService;

@Component
public class InitialisationConfig implements CommandLineRunner {
    private final InitialisationService service;

    public InitialisationConfig(InitialisationService service) {
        this.service = service;
    }

    public void run(String... args) {
        service.initialiser();
    }
}
