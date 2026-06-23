package com.monexo.config.jwt;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@Configuration
@EnableWebSecurity
@EnableWebMvc
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {

	@Autowired
	private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

	@Autowired
	private UserDetailsService jwtUserDetailsService;

	@Autowired
	private JwtRequestFilter jwtRequestFilter;

	@Autowired
	public void configureGlobal(AuthenticationManagerBuilder auth) throws Exception {
		auth.userDetailsService(jwtUserDetailsService).passwordEncoder(passwordEncoder());
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	@Override
	public AuthenticationManager authenticationManagerBean() throws Exception {
		return super.authenticationManagerBean();
	}

@Value("${spring.profiles.active}")
	private String profile;
	
	public static String[] concatenateArrays(String[] array1, String[] array2) {
		int length1 = array1.length;
		int length2 = array2.length;
		String[] result = new String[length1 + length2];
		System.arraycopy(array1, 0, result, 0, length1);
		System.arraycopy(array2, 0, result, length1, length2);
		return result;
	}	


	@Override
	protected void configure(HttpSecurity httpSecurity) throws Exception {

		String[] matchApiUrl = new String[]{"/t-c","/monexo-service-v1","/static/*","/img/*","/static/img/*","static/img/*","/pandetails", "/login/verifyOtp", "/login/sendOtp",
		"/deleteUserOnUat","/getSegementByUser","/getAppVerBorrower","/setSegementForUser","/partner-t-c","/autoLoginByUser","/jwtTokenBySfUser","/test-for-enc-dec",
		"/saveSipDataFromLotasPay","/withdrawal","/signup/verifyOtp", "/signup/sendOtp", "/webhookendpoint3","/cash-free-payment-getway-envet", 
		"/deleteUsersByMobile/*","/activeAccount/*","/txn/*","/sip-txn/*","/prod-data/*","/verify-otp","/getAppVersion","/lotas-pay-payment-getway-envet-test",
		"/lotas-pay-payment-getway-envet","/getAppVerPartner","/encrypt","/decrypt","/getOffer","/flyyRefer","/getOne",
		"/partnerIos","/partnerAndroid","/investerIos","/investerAndroid","/appsFlyIdUpdate","/flyEventcount",
		"/getVideosData","/getAutoinvestDate","/getPortfolioDetails","/getReferByData","/flyEventcounttest","/dailyInvesterReport","/portfolioRiskDetails","/v2/getAmountDetails"
				,"/monthlyInvesterReport","/portfolioTabStatus","/prod-mip-data-update","/prod-mip-man-diff","/getDeleqDetails","/bankDetailByCid","/prod-mipFlag-updateJava","/test"
				,"/paymentLink/*","/shorternUrl","/redirectView","/getFirstFundTransfer","/authorize","/v2/webhookendpoint3","/createMoeuser","/sipLumpsumData","/moEventTrigger"
				,"/tartanPanDetails","/multipleSipType", "/testCron", "/getExcelData", "/uploadNachResponse", "/getMsipAmount", "/updateOldSipdata", "/mailtest", "/uploadIfsc", "/sipStausMail"};

			String[] swaggerApiUrl = new String[]{"/v3/api-docs","/v2/api-docs","/swagger-resources/**","/swagger-ui/**","/webjars/**","/partnerClient","/getAuthTwoToken","/validateMandate","/createMandate","/executeMandate","/checkMandateStatus","/predebitNotification","/monexoUpiCallBack","/getNameMatch"};

		//swagger integrate only uat or dev
			if(profile.equalsIgnoreCase("uat") || profile.equalsIgnoreCase("dev")) {
				matchApiUrl = concatenateArrays(matchApiUrl,swaggerApiUrl);
			}
//		httpSecurity.cors();
		httpSecurity
		   .headers()
		   .frameOptions()
	         .deny();
		//spring security byPass
		httpSecurity.cors().and().csrf().disable()
				.authorizeRequests().antMatchers(matchApiUrl)
				.permitAll().
				anyRequest().authenticated().and().exceptionHandling()
				.authenticationEntryPoint(jwtAuthenticationEntryPoint).and().sessionManagement()
				.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
		httpSecurity.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);
	}

}