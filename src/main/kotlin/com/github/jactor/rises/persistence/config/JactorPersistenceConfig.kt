package com.github.jactor.rises.persistence.config

import com.github.jactor.rises.persistence.JactorPersistence
import com.github.jactor.rises.shared.serialization.JsonMapper
import io.swagger.v3.oas.annotations.OpenAPIDefinition
import io.swagger.v3.oas.annotations.info.Info
import org.springframework.boot.CommandLineRunner
import org.springframework.context.ApplicationContext
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.EnableAspectJAutoProxy
import tools.jackson.databind.ObjectMapper

@Configuration
@EnableAspectJAutoProxy
@OpenAPIDefinition(info = Info(title = "jactor-persistence.misc", version = "v2"))
class JactorPersistenceConfig {
    @Bean
    fun commandLineRunner(applicationContext: ApplicationContext): CommandLineRunner = CommandLineRunner {
        JactorPersistence.inspect(applicationContext, it)
    }

    @Bean
    fun objectMapper(): ObjectMapper = JsonMapper.objectMapper
}
