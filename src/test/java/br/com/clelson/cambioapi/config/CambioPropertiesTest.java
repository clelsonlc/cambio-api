package br.com.clelson.cambioapi.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration; // <-- Pacote atualizado no Boot 4

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class CambioPropertiesTest {
    @EnableConfigurationProperties(CambioProperties.class)
    static class TestConfig {}

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(TestConfig.class);

    @Test
    @DisplayName("Deve carregar CambioProperties com sucesso quando as alíquotas forem válidas")
    void deveCarregarPropriedadesValidas() {
        contextRunner
                .withPropertyValues(
                        "app.cambio.iof.compra-me=0.0038",
                        "app.cambio.iof.venda-me=0.0110"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(CambioProperties.class);

                    CambioProperties props = context.getBean(CambioProperties.class);
                    assertThat(props.iof().compraMe()).isEqualByComparingTo(new BigDecimal("0.0038"));
                    assertThat(props.iof().vendaMe()).isEqualByComparingTo(new BigDecimal("0.0110"));
                });
    }

    @Test
    @DisplayName("Deve permitir alíquota zero (isenção de IOF)")
    void devePermitirAliquotaZero() {
        contextRunner
                .withPropertyValues(
                        "app.cambio.iof.compra-me=0.0",
                        "app.cambio.iof.venda-me=0"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    CambioProperties props = context.getBean(CambioProperties.class);
                    assertThat(props.iof().compraMe()).isEqualByComparingTo(BigDecimal.ZERO);
                    assertThat(props.iof().vendaMe()).isEqualByComparingTo(BigDecimal.ZERO);
                });
    }

    @Test
    @DisplayName("Deve falhar no startup quando alguma alíquota não for informada")
    void deveFalharQuandoAliquotaAusente() {
        contextRunner
                .withPropertyValues(
                        "app.cambio.iof.compra-me=0.0038"
                        // venda-me ausente propositalmente
                )
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasStackTraceContaining("app.cambio.iof.venda-me");
                });
    }

    @Test
    @DisplayName("Deve falhar no startup quando a alíquota for negativa")
    void deveFalharQuandoAliquotaNegativa() {
        contextRunner
                .withPropertyValues(
                        "app.cambio.iof.compra-me=-0.0010",
                        "app.cambio.iof.venda-me=0.0110"
                )
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasStackTraceContaining("compraMe");
                });
    }

    @Test
    @DisplayName("Deve falhar no startup quando a alíquota ultrapassar 1.0 (erro de escala percentual)")
    void deveFalharQuandoAliquotaMaiorQueUm() {
        contextRunner
                .withPropertyValues(
                        "app.cambio.iof.compra-me=0.0038",
                        "app.cambio.iof.venda-me=1.10" // 110% em vez de 1.10%
                )
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasStackTraceContaining("vendaMe");
                });
    }
}