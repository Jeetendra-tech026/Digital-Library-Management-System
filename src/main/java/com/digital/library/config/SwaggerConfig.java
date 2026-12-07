package com.digital.library.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//Marks this as a Spring configuration class
@Configuration
public class SwaggerConfig {

    @Bean  //Registers the OpenAPI object in Spring
    public OpenAPI digitalLibraryOpenAPI() {

        //Defines API documentation
        return new OpenAPI()
                .info(new Info()
                        .title("Digital Library Managemnet System API")
                        .description("REST APIs for managing students, seats, memberships and payments")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Library Management API Team")));
    }
}
