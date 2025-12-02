package com.haui.config;

import com.haui.service.CustomUserDetailsService;
import com.haui.service.UserService;
import com.haui.service.userinfo.CustomOAuth2UserService;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.session.security.web.authentication.SpringSessionRememberMeServices;

@Configuration
@EnableMethodSecurity(securedEnabled = true)
public class SecurityConfiguration {

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public SpringSessionRememberMeServices rememberMeServices() {
                SpringSessionRememberMeServices r = new SpringSessionRememberMeServices();
                r.setAlwaysRemember(true);
                r.setValiditySeconds(7 * 24 * 60 * 60);
                return r;
        }

        @Bean
        public DaoAuthenticationProvider authProvider(
                        PasswordEncoder passwordEncoder,
                        CustomUserDetailsService customUserDetailsService) {

                DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
                authProvider.setUserDetailsService(customUserDetailsService);
                authProvider.setPasswordEncoder(passwordEncoder);
                return authProvider;
        }

        @Bean
        SecurityFilterChain filterChain(
                        HttpSecurity http,
                        UserService userService,
                        CustomUserDetailsService customUserDetailsService,
                        CustomRememberMeSuccessHandler rememberMeSuccessHandler,
                        CustomSuccessHandler customSuccessHandler,
                        CustomOAuth2UserService customOAuth2UserService // <-- THÊM Ở ĐÂY
        ) throws Exception {

                http.authorizeHttpRequests(auth -> auth
                                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.INCLUDE).permitAll()
                                .requestMatchers("/home", "/home/**", "/home/signin",
                                                "/css/**", "/js/**", "/images/**",
                                                "/client/**", "/product/**",
                                                "/signup/**",
                                                "/api/chat/**")
                                .permitAll()
                                .requestMatchers("/api/qr/**").permitAll()
                                .requestMatchers("/admin/**").hasAnyRole("ADMIN", "STAFF")
                                .requestMatchers("/admin/chat/**").hasAnyRole("ADMIN", "STAFF")
                                .anyRequest().authenticated())
                                .csrf(csrf -> csrf.ignoringRequestMatchers(
                                                "/api/qr/**",
                                                "/api/chat/**"))
                                .oauth2Login(oauth2 -> oauth2
                                                .loginPage("/home/signin")
                                                .successHandler(customSuccessHandler)
                                                .failureUrl("/home/signin?error")
                                                .userInfoEndpoint(user -> user
                                                                .userService(customOAuth2UserService)))
                                .formLogin(form -> form
                                                .loginPage("/home/signin")
                                                .loginProcessingUrl("/home/signin")
                                                .successHandler(customSuccessHandler)
                                                .failureUrl("/home/signin?error")
                                                .permitAll())

                                .rememberMe(r -> r.rememberMeServices(rememberMeServices()))

                                .logout(logout -> logout
                                                .invalidateHttpSession(true)
                                                .deleteCookies("JSESSIONID"))

                                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))

                                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/qr/**"));

                return http.build();
        }
}
