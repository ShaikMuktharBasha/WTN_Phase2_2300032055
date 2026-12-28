package edu.wtn.faculty;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@org.springframework.context.annotation.Import(edu.wtn.common.BusinessConfiguration.class)
@org.springframework.boot.autoconfigure.domain.EntityScan({"edu.wtn.faculty","edu.wtn.common"})
@org.springframework.data.jpa.repository.config.EnableJpaRepositories({"edu.wtn.faculty","edu.wtn.common"})
@org.springframework.cloud.openfeign.EnableFeignClients
@SpringBootApplication
public class Application {
    public static void main(String[] args) { SpringApplication.run(Application.class,args); }
}
