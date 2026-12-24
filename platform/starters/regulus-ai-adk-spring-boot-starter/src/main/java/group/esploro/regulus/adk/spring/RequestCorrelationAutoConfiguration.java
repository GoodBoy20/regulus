package group.esploro.regulus.adk.spring;

import jakarta.servlet.DispatcherType;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;

import java.util.EnumSet;

@AutoConfiguration
@ConditionalOnWebApplication(
        type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass(name = {
        "jakarta.servlet.Filter",
        "org.springframework.web.filter.OncePerRequestFilter"
})
public class RequestCorrelationAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(name = "regulusRequestCorrelationFilter")
    public FilterRegistrationBean<RequestCorrelationFilter>
            regulusRequestCorrelationFilter() {

        FilterRegistrationBean<RequestCorrelationFilter> registration =
                new FilterRegistrationBean<>();

        registration.setFilter(new RequestCorrelationFilter());
        registration.setName("regulusRequestCorrelationFilter");
        registration.addUrlPatterns("/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);

        registration.setAsyncSupported(true);
        registration.setDispatcherTypes(EnumSet.of(
                DispatcherType.REQUEST,
                DispatcherType.ASYNC,
                DispatcherType.ERROR));

        return registration;
    }
}
