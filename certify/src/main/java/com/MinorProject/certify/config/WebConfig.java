package com.MinorProject.certify.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Decides which pages need a login. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Candidate pages
        registry.addInterceptor(new CandidateGuard())
                .addPathPatterns("/home", "/profile", "/profile/**", "/score",
                        "/certificates", "/certificates/**", "/resume/**", "/apply/**");

        // Admin pages (the login page "/admin" itself stays open)
        registry.addInterceptor(new AdminGuard())
                .addPathPatterns("/adminHome", "/addjob", "/handleform", "/allCandidates",
                        "/adminJobs", "/ranking", "/adminContent", "/admin/**")
                .excludePathPatterns("/admin");
    }
}
