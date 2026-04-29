package com.k8smock.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@Configuration
@EnableSwagger2
public class SwaggerConfig {

    @Bean
    public Docket coreApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.k8smock.controller"))
                .paths(PathSelectors.any())
                .build();
    }

    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("K8s Mock Cluster API")
                .description("Kubernetes集群模拟器 REST API — 支持全部标准K8s资源的CRUD操作\n\n"
                        + "**资源组:** core/v1 | apps/v1 | batch/v1 | networking.k8s.io/v1 | "
                        + "storage.k8s.io/v1 | rbac.authorization.k8s.io/v1 | autoscaling/v1")
                .version("v1.28.0-mock")
                .contact(new Contact("K8s Mock Team", "", ""))
                .build();
    }
}
