package com.redxun.dmp.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.ObjectPostProcessor;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.web.access.intercept.FilterSecurityInterceptor;
import org.springframework.web.client.RestTemplate;

/**
 * @author abao
 * @since 2023-07-17
 * 平台安全框架
 */
@Configuration
public class ClientWebsecurityConfigurer extends WebSecurityConfigurerAdapter {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    /**
     * 访问静态资源
     */
    @Override
    public void configure(WebSecurity web) {
        web.ignoring().antMatchers(
                "/css/**",
                "/js/**",
                "/favicon.ico",
                "/static/**",
                "/error");
    }

    /**
     * 配置HttpSecurity
     *
     * @param http HttpSecurity对象
     * @throws Exception 异常
     */
    @Override
    public void configure(HttpSecurity http) throws Exception {
        http.authorizeRequests()
                .antMatchers("/", "/login", "/demo/**", "/restApi/**", "/executor/**",
                        "/actuator/**", "/wxent/**", "/msg/**", "/classDefiner/**", "/pointDefiner/**", "/objectData/**", "/relation/**",
                        "/global/**", "/druid/**", "/v2/api-docs/**", "/interfaceAndMerge/**", "/physicalWorld/**", "/pathApi/**", "/configApi/**", "/feignTest/**", "/openApi/**", "/message/**").permitAll()
                // 所有其他请求都需要认证
                .anyRequest().authenticated()
                // 对请求进行处理
                .withObjectPostProcessor(urlObjectPostProcessor());

        // 不加会导致退出 不支持GET方式, 禁用CSRF保护
        http.csrf().disable();
    }

    /**
     * 返回一个URL对象后处理器实例
     *
     * @return URL对象后处理器实例
     */
    public ObjectPostProcessor urlObjectPostProcessor() {
        return new ObjectPostProcessor<FilterSecurityInterceptor>() {
            @Override
            public <O extends FilterSecurityInterceptor> O postProcess(O o) {
                return o;
            }
        };
    }
}
