package edu.wtn.student;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@org.springframework.context.annotation.Import(edu.wtn.common.BusinessConfiguration.class)
@org.springframework.boot.autoconfigure.domain.EntityScan({"edu.wtn.student","edu.wtn.common"})
@org.springframework.data.jpa.repository.config.EnableJpaRepositories({"edu.wtn.student","edu.wtn.common"})
@org.springframework.cloud.openfeign.EnableFeignClients
@io.swagger.v3.oas.annotations.OpenAPIDefinition(
    info=@io.swagger.v3.oas.annotations.info.Info(title="Students API",version="1.0",description="Student directory, profiles and a discovery-backed course catalogue"),
    security=@io.swagger.v3.oas.annotations.security.SecurityRequirement(name="bearerAuth"))
@io.swagger.v3.oas.annotations.security.SecurityScheme(name="bearerAuth",
    type=io.swagger.v3.oas.annotations.enums.SecuritySchemeType.HTTP,scheme="bearer",bearerFormat="JWT")
@SpringBootApplication
public class Application {
    public static void main(String[] args) { SpringApplication.run(Application.class,args); }
}
