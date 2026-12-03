package ru.kirich.musicservice.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
public class SecurityConfiguration {

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, SecurityErrorHandler errors) throws Exception {
        var api = PathPatternRequestMatcher.withDefaults().matcher("/api/**");
        var login = new LoginUrlAuthenticationEntryPoint("/users/login");
        var requestCache = new HttpSessionRequestCache();
        requestCache.setRequestMatcher(request -> "GET".equals(request.getMethod()) && !api.matches(request));

        return http
                .authorizeHttpRequests(authorize -> authorize
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/artists/add", "/artists/*/edit").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/artists", "/artists/*", "/artists/*/delete",
                                "/api/artists", "/api/artists/*/listeners-quantity").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/artists/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/artists/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/", "/css/**", "/artists/**", "/api/artists/**",
                                "/api/csrf", "/users/login", "/users/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/users/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/users/profile").authenticated()
                        .requestMatchers(HttpMethod.GET, "/users", "/users/*", "/users/*/edit").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/users/*", "/users/*/delete").hasRole("ADMIN")
                        .anyRequest().denyAll())
                .requestCache(cache -> cache.requestCache(requestCache))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, exception) ->
                                (api.matches(request) ? errors : login).commence(request, response, exception))
                        .accessDeniedHandler(errors))
                .formLogin(form -> form
                        .loginPage("/users/login")
                        .loginProcessingUrl("/users/login")
                        .defaultSuccessUrl("/users/profile", false)
                        .failureUrl("/users/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/users/logout")
                        .logoutSuccessUrl("/")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID"))
                .build();
    }
}
