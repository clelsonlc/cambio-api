package br.com.clelson.cambioapi.config;

import br.com.clelson.cambioapi.client.CotacaoClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.web.client.RestClient;

import java.time.Clock;

@Configuration
public class AppConfig {
    private static final Logger log = LoggerFactory.getLogger(AppConfig.class);

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    @Scope("prototype")
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public ApplicationRunner logProvedorCotacao(CotacaoClient cotacaoClient) {
        return args -> log.info(">>> Provedor de cotações ativo: {} <<<",
                cotacaoClient.getClass().getSimpleName());
    }
}
