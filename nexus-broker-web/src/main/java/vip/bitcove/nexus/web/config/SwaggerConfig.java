package vip.bitcove.nexus.web.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.ParameterBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.schema.ModelRef;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Parameter;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;
import vip.bitcove.nexus.web.data.PredefineHeaders;

import java.util.ArrayList;
import java.util.List;

@Configuration
@EnableSwagger2
@Profile(
        {"dev", "test"}
)
public class SwaggerConfig {

    @Bean
    public Docket createRestApi() {
        List<Parameter> pars = new ArrayList<>();
        pars.add(new ParameterBuilder()
                .name(PredefineHeaders.Token.getHeader())
                .description("令牌")
                .modelRef(new ModelRef("string"))
                .parameterType("header")
                .required(false)
                .build());
        pars.add(new ParameterBuilder()
                .name(PredefineHeaders.Locale.getHeader())
                .description("地区语言偏好")
                .modelRef(new ModelRef("string"))
                .parameterType("header")
                .required(false)
                .build());
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .globalOperationParameters(pars)
                .select()
                .apis(RequestHandlerSelectors.basePackage("vip.bitcove"))
                .paths(PathSelectors.any())
                .build();
    }


    private static ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("Fxdx API Documents")
                .description("Fxdx API Documents")
                .termsOfServiceUrl("https://www.google.com")
                .version("1.0")
                .build();
    }
}
