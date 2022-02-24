package vip.bitcove.nexus.web.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import vip.bitcove.nexus.web.component.BaseInterceptor;
import vip.bitcove.nexus.web.component.MakerAccessInterceptor;
import vip.bitcove.nexus.web.component.PrivateAccessInterceptor;
import vip.bitcove.nexus.web.component.RedisCredentials;

/**
 * @author yehuan
 */
@Configuration
public class InterceptorConfig implements WebMvcConfigurer {

    @Autowired
    PrivateAccessInterceptor privateAccessInterceptor;

    @Autowired
    BaseInterceptor baseInterceptor;

    @Autowired
    MakerAccessInterceptor makerAccessInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(baseInterceptor).addPathPatterns(baseInterceptor.includePaths());
        registry.addInterceptor(privateAccessInterceptor).addPathPatterns(privateAccessInterceptor.includePaths());
        registry.addInterceptor(makerAccessInterceptor).addPathPatterns(makerAccessInterceptor.includePaths());
    }

    @Bean
    public PrivateAccessInterceptor v2AuthInterceptor(@Autowired RedisCredentials credentials) {
        return new PrivateAccessInterceptor(credentials);
    }

    @Bean
    public MakerAccessInterceptor makerAccessInterceptor() {
        return new MakerAccessInterceptor();
    }

    @Bean
    public BaseInterceptor localeInterceptor() {
        return new BaseInterceptor();
    }
}
