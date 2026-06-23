package com.monexo.config;

import java.util.Arrays;
import java.util.Properties;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.templateresolver.ITemplateResolver;

import com.utility.HeaderComponent;

@Configuration
public class BeanConfig {
	
	@Value("${spring.mail.host}")
	private String mailHost;
	
	@Value("${spring.mail.port}")
	private int mailPort;
	
	@Value("${spring.mail.username}")
	private String mailUserName;
	
	@Value("${spring.mail.password}")
	private String mailPassword;
	
	@Value("${spring.mail.properties.mail.smtp.auth}")
	private String mailAuth;
	@Value("${spring.mail.properties.mail.smtp.starttls.enable}")
	private String mailEnable;
	
	
	@Bean
	public RestTemplate rest() {
		return new RestTemplate();
	}

	@Bean
	public HeaderComponent header() {
		return new HeaderComponent();
	}
	
	/*
	 * @Bean CorsConfigurationSource corsConfigurationSource() { CorsConfiguration
	 * configuration = new CorsConfiguration();
	 * configuration.addAllowedOriginPattern("*");
	 * configuration.setAllowCredentials(true);
	 * configuration.setAllowedHeaders(Arrays.asList("Access-Control-Allow-Headers",
	 * "Access-Control-Allow-Origin","Access-Control-Request-Method",
	 * "Access-Control-Request-Headers","Origin","Cache-Control", "Content-Type",
	 * "Authorization")); configuration.setAllowedMethods(Arrays.asList("DELETE",
	 * "GET", "POST", "PATCH", "PUT")); //
	 * configuration.setAllowedOrigins(Arrays.asList("*"));
	 * UrlBasedCorsConfigurationSource source = new
	 * UrlBasedCorsConfigurationSource(); source.registerCorsConfiguration("/**",
	 * configuration); return source; }
	 */
	
	
	@Bean
    public CorsConfigurationSource corsConfigurationSource() {
        final CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
//        configuration.setAllowCredentials(true);
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setExposedHeaders(Arrays.asList("x-auth-token", "xsrf-token", "Access-Control-Allow-Origin"));
        final UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
	@Bean
	public JavaMailSender getJavaMailSender() {
	    JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
	    mailSender.setHost(mailHost);
	    mailSender.setPort(mailPort);
	    
	    mailSender.setUsername(mailUserName);
	    mailSender.setPassword(mailPassword);
	    
	    Properties props = mailSender.getJavaMailProperties();
	    props.put("mail.transport.protocol", "smtp");
//	    props.put("mail.smtp.auth", mailAuth);
	    props.put("mail.smtp.starttls.enable", mailEnable);
	    props.put("mail.debug", "true");
	    
	    props.put("mail.from.email", mailUserName);


        return mailSender;
	}
	@Bean
	public ITemplateResolver thymeleafTemplateResolver() {
	    ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
	    templateResolver.setPrefix("mail-templates/");
	    templateResolver.setSuffix(".html");
	    templateResolver.setTemplateMode("HTML");
	    templateResolver.setCharacterEncoding("UTF-8");
	    return templateResolver;
	}
	

	
	
}
