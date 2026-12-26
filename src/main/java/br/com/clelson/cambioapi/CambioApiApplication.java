package br.com.clelson.cambioapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CambioApiApplication {
  public static void main(String[] args) {
    SpringApplication.run(CambioApiApplication.class, args);
  }
}
