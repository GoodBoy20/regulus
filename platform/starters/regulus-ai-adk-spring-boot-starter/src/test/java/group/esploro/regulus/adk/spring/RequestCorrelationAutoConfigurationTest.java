package group.esploro.regulus.adk.spring;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.core.Ordered;

import static org.assertj.core.api.Assertions.assertThat;

class RequestCorrelationAutoConfigurationTest {

    @Test
    void registersFilterInServletApplication() {

        new WebApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(
                        RequestCorrelationAutoConfiguration.class))
                .run(context -> {

                    assertThat(context).hasSingleBean(
                            FilterRegistrationBean.class);

                    FilterRegistrationBean<?> registration =
                            context.getBean(FilterRegistrationBean.class);

                    assertThat(registration.getFilter())
                            .isInstanceOf(RequestCorrelationFilter.class);

                    assertThat(registration.getUrlPatterns())
                            .containsExactly("/*");

                    assertThat(registration.getOrder())
                            .isEqualTo(Ordered.HIGHEST_PRECEDENCE);
                });
    }

    @Test
    void doesNotRegisterFilterInNonWebApplication() {

        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(
                        RequestCorrelationAutoConfiguration.class))
                .run(context -> {

                    assertThat(context).hasNotFailed();

                    assertThat(context).doesNotHaveBean(
                            FilterRegistrationBean.class);
                });
    }
}
