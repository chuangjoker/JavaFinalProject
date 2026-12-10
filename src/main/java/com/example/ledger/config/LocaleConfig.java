package com.example.ledger.config;

import java.time.Duration;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

/**
 * Two languages: Traditional Chinese (default) and English. The choice is kept in a cookie so it survives
 * logging in and out; any page accepts {@code ?lang=en} or {@code ?lang=zh} to change it.
 */
@Configuration
public class LocaleConfig implements WebMvcConfigurer {

    public static final String PARAM = "lang";

    private final Locale defaultLocale;

    public LocaleConfig(@Value("${ledger.language:zh-TW}") String language) {
        this.defaultLocale = StringUtils.parseLocale(language);
    }

    @Bean
    LocaleResolver localeResolver() {
        CookieLocaleResolver resolver = new CookieLocaleResolver(PARAM);
        resolver.setDefaultLocale(defaultLocale);
        resolver.setCookieMaxAge(Duration.ofDays(365));
        return resolver;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName(PARAM);
        registry.addInterceptor(interceptor);
    }
}
