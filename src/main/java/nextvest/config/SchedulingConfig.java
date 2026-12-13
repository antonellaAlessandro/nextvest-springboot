package nextvest.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

// Activa las tareas programadas (@Scheduled). Hoy se usa para el resumen semanal.
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
