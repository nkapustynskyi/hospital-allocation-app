package pl.lodz.p.edu.hospitalweb;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.List;
import java.util.Locale;

@Configuration
public class WebLocaleConfiguration {
    @Bean
    public LocaleResolver localeResolver() {
        Locale polish = Locale.forLanguageTag("pl");
        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();
        resolver.setSupportedLocales(List.of(polish, Locale.ENGLISH));
        resolver.setDefaultLocale(polish);
        return resolver;
    }
}
