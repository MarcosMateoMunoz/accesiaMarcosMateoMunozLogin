package org.iesalixar.daw2.dwese2627_ud04_examen.config;

import org.iesalixar.daw2.dwese2627_ud04_examen.handlers.CustomOAuth2FailureHandler;
import org.iesalixar.daw2.dwese2627_ud04_examen.handlers.CustomOAuth2SuccessHandler;
import org.iesalixar.daw2.dwese2627_ud04_examen.services.CustomUserDetailsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Seguridad de la aplicación:
 * - Login con formulario contra la tabla usuarios (CustomUserDetailsService + BCrypt).
 * - Login con GitHub y Google (oauth2Login) usando nuestros handlers.
 * - /usuarios solo ADMIN, /establecimientos solo USER, el resto autenticado.
 * - @EnableMethodSecurity activa @PreAuthorize: los controllers repiten la regla del rol
 *   como segunda capa (si alguien cambia las URLs de aquí, el método sigue protegido).
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)   // Activa @PreAuthorize
public class SecurityConfig {

    // Logger para registrar eventos en esta clase
    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    // Carga los usuarios de la tabla usuarios para el login con formulario
    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    // Se ejecuta cuando GitHub/Google autentican al usuario correctamente
    @Autowired
    private CustomOAuth2SuccessHandler customOAuth2SuccessHandler;

    // Se ejecuta cuando falla el login con GitHub/Google
    @Autowired
    private CustomOAuth2FailureHandler customOAuth2FailureHandler;

    /**
     * Define la cadena de filtros de seguridad: qué URLs son públicas, qué rol necesita
     * cada parte de la aplicación y cómo se inicia y se cierra la sesión.
     * <p>
     * Las reglas se evalúan en orden y se aplica la primera que coincide.
     *
     * @param http objeto de Spring Security para configurar la seguridad HTTP.
     * @return la cadena de filtros construida.
     * @throws Exception si hay un error en la configuración.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        logger.info("Configurando la seguridad");
        http
                .authorizeHttpRequests(auth -> auth
                        // Acceso anónimo: inicio, recursos estáticos, login, reseteo de contraseña y errores
                        .requestMatchers("/", "/js/**", "/css/**", "/images/**",
                                "/login", "/auth/**", "/error", "/error/**").permitAll()
                        // CRUD de usuarios: solo ADMIN
                        .requestMatchers("/usuarios", "/usuarios/**").hasRole("ADMIN")
                        // CRUD de establecimientos y tipos de entrada: solo USER (usuario normal)
                        .requestMatchers("/establecimientos", "/establecimientos/**", "/tipos-entrada", "/tipos-entrada/**").hasRole("USER")
                        // Cualquier otra (perfil, imágenes subidas...) requiere estar logueado
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")              // Página de login propia
                        .defaultSuccessUrl("/", true)     // Tras el login, al inicio
                        .permitAll())
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/login")              // Reutiliza la página de login
                        .successHandler(customOAuth2SuccessHandler)
                        .failureHandler(customOAuth2FailureHandler))
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")   // Tras cerrar sesión, al login con aviso
                        .permitAll())
                // La sesión se crea solo cuando hace falta (al iniciar sesión)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED));
        return http.build();
    }

    /**
     * Autenticación "JDBC": busca el usuario en la BD con {@link CustomUserDetailsService}
     * y compara la contraseña escrita con el hash BCrypt guardado.
     *
     * @return el proveedor de autenticación que usa el formulario de login.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * Codificador de contraseñas BCrypt. Se usa para cifrar las contraseñas al guardarlas
     * y para comprobarlas en el login.
     *
     * @return un {@link BCryptPasswordEncoder}.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
