
package interdisciplinar.com.interdisciplinar.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.authorizeHttpRequests(auth -> auth

            // =========================================
            // PÁGINAS E RECURSOS PÚBLICOS
            // =========================================

            .requestMatchers(
                HttpMethod.GET,
                "/",
                "/login",
                "/usuarios/criar",
                "/css/**",
                "/js/**",
                "/img/**",
                "/copas/**",
                "/virtualcup"
            ).permitAll()

            // =========================================
            // CADASTRO PÚBLICO DE USUÁRIOS
            // =========================================

            .requestMatchers(
                HttpMethod.POST,
                "/usuarios/salvar"
            ).permitAll()

            // =========================================
            // GERENCIAMENTO DE USUÁRIOS
            // SOMENTE ADMINISTRADOR
            // =========================================

            .requestMatchers(
                "/usuarios/**"
            ).hasRole("ADMIN")

            // =========================================
            // GERENCIAMENTO DE ESTÁDIOS
            // SOMENTE ADMINISTRADOR
            // =========================================

            // Listagem de estádios para usuários
.requestMatchers(
    HttpMethod.GET,
    "/estadios/cliente"
).hasRole("USER")

            // Gerenciamento de estádios: somente ADMIN
            .requestMatchers(
                "/estadios/**"
            ).hasRole("ADMIN")

            // =========================================
            // GERENCIAMENTO DE SELEÇÕES
            // SOMENTE ADMINISTRADOR
            // =========================================
            // Gerenciamento de seleções: somente ADMIN

            .requestMatchers(
    HttpMethod.GET,
    "/selecoes/cliente"
).hasAnyRole("USER", "ADMIN")

            .requestMatchers(
                "/selecoes/**"
            ).hasRole("ADMIN")

            // =========================================
            // GERENCIAMENTO DE PARTIDAS
            // SOMENTE ADMINISTRADOR
            // =========================================

            .requestMatchers(
                "/partidas/**"
            ).hasRole("ADMIN")
            // Gerenciamento de partidas: somente ADMIN
            .requestMatchers(HttpMethod.GET, "/partidas/cliente")
.hasAnyRole("USER", "ADMIN")

.requestMatchers("/partidas/**").hasRole("ADMIN")

            // =========================================
            // DEMAIS ÁREAS ADMINISTRATIVAS
            // =========================================

            .requestMatchers(
                "/admin/**",
                "/virtualcup/admin/**"
            ).hasRole("ADMIN")

            // =========================================
            // ÁREA DO USUÁRIO COMUM
            // =========================================

            .requestMatchers(
                "/virtualcup/cliente/**"
            ).hasRole("USER")

            // =========================================
            // ARQUIVOS DE IMAGEM
            // ADMIN OU USUÁRIO AUTENTICADO
            // =========================================

            .requestMatchers(
                "/uploads/**"
            ).authenticated()

            // =========================================
            // OUTRAS FUNCIONALIDADES AUTENTICADAS
            // =========================================

            .requestMatchers(
                "/perfil/**"
            ).authenticated()

            // =========================================
            // DEMAIS ROTAS
            // =========================================

            .anyRequest().authenticated()
        )

        // =========================================
        // CONFIGURAÇÃO DE LOGIN
        // =========================================

        .formLogin(form -> form

            .loginPage("/login")
            .usernameParameter("email")
            .passwordParameter("senha")

            .successHandler((request, response, authentication) -> {

                boolean admin = authentication.getAuthorities().stream()
                    .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                    );

                if (admin) {

                    response.sendRedirect(
                        request.getContextPath() + "/virtualcup/admin/home"
                    );

                } else {

                    response.sendRedirect(
                        request.getContextPath() + "/virtualcup/cliente/home"
                    );

                }
            })

            .failureUrl("/login?erro")
            .permitAll()
        )

        // =========================================
        // CONFIGURAÇÃO DE LOGOUT
        // =========================================

        .logout(logout -> logout
            .logoutSuccessUrl("/login?logout")
            .permitAll()
        );

        return http.build();
    }

    // =========================================
    // CRIPTOGRAFIA DAS SENHAS
    // =========================================

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
