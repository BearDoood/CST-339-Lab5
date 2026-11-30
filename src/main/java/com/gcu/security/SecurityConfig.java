package com.gcu.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;

@Configuration
@EnableWebSecurity
public class SecurityConfig
{
    // BCrypt checks logins and hashes new passwords
    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }

    // remembers the page a visitor wanted before logging in, but never an api address
    @Bean
    public RequestCache requestCache()
    {
        HttpSessionRequestCache cache = new HttpSessionRequestCache();
        cache.setRequestMatcher(request -> !request.getRequestURI().startsWith("/api/"));
        cache.setMatchingRequestParameterName(null);
        return cache;
    }

    // after login, send users with a temporary password to the change page
    @Bean
    public AuthenticationSuccessHandler loginSuccessHandler(RequestCache requestCache)
    {
        SavedRequestAwareAuthenticationSuccessHandler normal = new SavedRequestAwareAuthenticationSuccessHandler();
        normal.setDefaultTargetUrl("/");
        normal.setRequestCache(requestCache);

        return (request, response, authentication) ->
        {
            Object principal = authentication.getPrincipal();
            if (principal instanceof AppUserDetails details && details.isPasswordChangeRequired())
            {
                response.sendRedirect(request.getContextPath() + "/password/change");
                return;
            }
            normal.onAuthenticationSuccess(request, response, authentication);
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationSuccessHandler loginSuccessHandler,
                                                   RequestCache requestCache) throws Exception
    {
        http
            .requestCache(cache -> cache.requestCache(requestCache))
            .authorizeHttpRequests(auth -> auth
                // public pages and static files
                .requestMatchers("/", "/register", "/login", "/error").permitAll()
                .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", "/favicon.ico").permitAll()

                // swagger page and the openapi docs are public, the api calls behind them are not
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()

                // user administration is admin only
                .requestMatchers("/admin/**").hasRole("ADMIN")

                // api rules by method, user can read and admin can do everything
                .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.HEAD, "/api/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers("/api/**").hasRole("ADMIN")

                // anything else needs a login
                .anyRequest().authenticated())

            // browser login for the thymeleaf pages
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler(loginSuccessHandler)
                .failureUrl("/login?error")
                .permitAll())

            // basic auth for swagger and postman
            // wrong basic credentials give a plain 401, so the browser does not show its own login box
            .httpBasic(basic -> basic.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll())

            // api clients get a plain 401 instead of a redirect to the login page
            .exceptionHandling(ex -> ex
                .defaultAuthenticationEntryPointFor(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                    request -> request.getRequestURI().startsWith("/api/")))

            // api calls from postman and swagger do not carry a csrf token, forms still do
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"));

        return http.build();
    }
}
