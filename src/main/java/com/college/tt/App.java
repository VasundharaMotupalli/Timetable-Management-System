package com.college.tt;

import com.college.tt.Models.User;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@SpringBootApplication
@EnableJpaRepositories(considerNestedRepositories = true)
public class App {
  public static void main(String[] args) { SpringApplication.run(App.class, args); }

  @Bean PasswordEncoder encoder() { return new BCryptPasswordEncoder(); }

  @Bean UserDetailsService userDetails(Repos.Users users) {
    return name -> users.findByUsername(name)
      .map(u -> org.springframework.security.core.userdetails.User.withUsername(u.username)
          .password(u.password).roles(u.role).build())
      .orElseThrow(() -> new UsernameNotFoundException(name));
  }

  @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
    return http.csrf(c -> c.disable())   // credentials go in a header set by JS, no cookies
      .authorizeHttpRequests(a -> a.requestMatchers("/api/admin/**").hasRole("ADMIN")
          .requestMatchers("/api/**").authenticated().anyRequest().permitAll())
      .httpBasic(b -> b.authenticationEntryPoint((req, res, e) -> res.sendError(401)))
      .build();
  }

  @Bean CommandLineRunner seed(Repos.Users users, PasswordEncoder enc) {
    return args -> {
      if (users.count() > 0) return;
      User u = new User();
      u.username = "admin"; u.name = "Administrator"; u.role = "ADMIN";
      u.password = enc.encode("admin123");
      users.save(u);
    };
  }
}
