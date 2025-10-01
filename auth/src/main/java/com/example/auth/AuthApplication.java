package com.example.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.sql.DataSource;
import java.security.Principal;
import java.util.Map;

import static org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer.authorizationServer;

@SpringBootApplication
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }

    // authentication
    // authorization

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

//    @Bean
//    Customizer <HttpSecurity> httpSecurityCustomizer() {
//        return httpSecurity -> {
//            httpSecurity.httpBasic(Customizer.withDefaults());
//        }
//    }

    @Bean
    SecurityFilterChain httpSecurityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .with(authorizationServer(), as -> as.oidc(Customizer.withDefaults()))
                .formLogin(Customizer.withDefaults())
                .httpBasic(Customizer.withDefaults())
                .webAuthn(wa -> wa
                        .rpName("dev2next")
                        .rpId("localhost")
                        .allowedOrigins("http://localhost:9090")
                )
                .oneTimeTokenLogin(ott -> ott
                        .tokenGenerationSuccessHandler((_, response, oneTimeToken) -> {

                            response.getWriter().println("you've got console mail!");
                            response.setHeader(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_PLAIN_VALUE);

                            System.out.println("please go to http://localhost:9090/login/ott?token=" +
                                    oneTimeToken.getTokenValue());
                        }))
                .authorizeHttpRequests(a -> a.anyRequest().authenticated())
                .build();
    }


    @Bean
    UserDetailsPasswordService userDetailsService(JdbcUserDetailsManager detailsManager) {
        return (user, newPassword) -> {
            var build = User.withUserDetails(user).password(newPassword).build();
            detailsManager.updateUser(
                    build
            );
            return build;
        };
    }

    @Bean
    JdbcUserDetailsManager jdbcUserDetailsManager(DataSource dataSource) {
        return new JdbcUserDetailsManager(dataSource);
    }

//    @Bean
//    InMemoryUserDetailsManager inMemoryUserDetailsManager(PasswordEncoder pw) {
//        var pw1 = pw.encode("pw");
//        IO.println(pw1);
//        return new InMemoryUserDetailsManager(
//                User.withUsername("josh").password(pw1)
//                        .roles("USER").build());
//    }


}

@Controller
@ResponseBody
class MeController {

    @GetMapping("/")
    Map<String, String> hello(Principal principal) {
        return Map.of("name", principal.getName());
    }
}