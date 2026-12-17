package unla.epicentro.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.http.MediaType;
import tools.jackson.databind.ObjectMapper;
import unla.epicentro.dtos.ErrorApi;

@Configuration
public class SecurityConfig {

	@Bean
	@Order(1)
	public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http, ObjectMapper mapper) throws Exception {
		AuthenticationEntryPoint sinAutenticacion = (request, response, ex) -> {
			response.setStatus(401);
			response.setHeader("WWW-Authenticate", "Basic realm=\"Epicentro Gourmet\"");
			response.setContentType(MediaType.APPLICATION_JSON_VALUE);
			response.setCharacterEncoding("UTF-8");
			mapper.writeValue(response.getOutputStream(), new ErrorApi(401, "Credenciales ausentes o incorrectas"));
		};
		return http.securityMatcher("/api/**")
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/api/platos", "/api/platos/**").hasRole("RESPONSABLE")
						.anyRequest().authenticated())
				.httpBasic(basic -> basic.authenticationEntryPoint(sinAutenticacion))
				.exceptionHandling(errors -> errors.authenticationEntryPoint(sinAutenticacion)
						.accessDeniedHandler((request, response, ex) -> {
							response.setStatus(403);
							response.setContentType(MediaType.APPLICATION_JSON_VALUE);
							response.setCharacterEncoding("UTF-8");
							mapper.writeValue(response.getOutputStream(), new ErrorApi(403, "El usuario no tiene el rol requerido"));
						}))
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.csrf(csrf -> csrf.disable())
				.build();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
				.requestMatchers("/", "/registro", "/login", "/css/**", "/img/**", "/error").permitAll()
				.requestMatchers("/admin/**").hasRole("ADMINISTRADOR")
				.requestMatchers("/responsable/**").hasRole("RESPONSABLE")
				.requestMatchers("/empleado/**").hasRole("EMPLEADO")
				.requestMatchers("/canon/**").hasRole("RESPONSABLE")
				.anyRequest().authenticated())
			.formLogin(form -> form
				.loginPage("/login")
				.defaultSuccessUrl("/home", true)
				.permitAll())
			.logout(logout -> logout
				.logoutSuccessUrl("/")
				.permitAll());
		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
