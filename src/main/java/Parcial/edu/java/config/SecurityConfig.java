package Parcial.edu.java.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/login", "/despedida", "/css/**", "/js/**", "/img/**").permitAll()
			
				.requestMatchers("/usuarios/**", "/roles/**", "/reportes/**").hasRole("ADMINISTRADOR")
				
				.requestMatchers("/producto/nuevo", "/producto/guardar", "/producto/editar/**",
						"/producto/actualizar", "/producto/eliminar/**").hasRole("ADMINISTRADOR")
				
				.requestMatchers("/inicio", "/cambiar-password", "/producto/**", "/movimientos/**")
					.hasAnyRole("ADMINISTRADOR", "EMPLEADO")
				.anyRequest().authenticated()
			)
			.formLogin(form -> form
				.loginPage("/login")
				.loginProcessingUrl("/login")
				.usernameParameter("username")
				.passwordParameter("password")
				.defaultSuccessUrl("/inicio", true)
				.failureUrl("/login?error=true")
				.permitAll()
			)
			.logout(logout -> logout
				.logoutUrl("/logout")
				.logoutSuccessUrl("/despedida")
				.invalidateHttpSession(true)
				.clearAuthentication(true)
				.permitAll()
			);

		return http.build();
	}
}
