package com.krishokbondhu.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import com.krishokbondhu.service.FileStorageService;

import java.time.Duration;
import java.util.Locale;

/** বাংলা / English: ?lang=bn বা ?lang=en দিলে ভাষা বদলায় এবং কুকিতে মনে থাকে। */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final FileStorageService files;

    public WebConfig(FileStorageService files) {
        this.files = files;
    }

    /** আপলোড করা ছবি /uploads/... লিংকে দেখানো হয়। */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = files.getRoot().toUri().toString();
        if (!location.endsWith("/")) {
            location += "/";
        }
        registry.addResourceHandler("/uploads/**").addResourceLocations(location);
    }

    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver resolver = new CookieLocaleResolver("lang");
        resolver.setDefaultLocale(Locale.forLanguageTag("bn"));
        resolver.setCookieMaxAge(Duration.ofDays(365));
        return resolver;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        registry.addInterceptor(interceptor);
    }
}
