package csu.web.mypetstore.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
                    @Override
                    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
                        String uri = request.getRequestURI();
                        System.out.println("Interceptor checking: " + uri);
                        
                        // 排除登录相关路径
                        if (uri.equals(request.getContextPath() + "/admin/login")) {
                            return true;
                        }
                        
                        HttpSession session = request.getSession();
                        Object admin = session.getAttribute("admin");
                        
                        if (admin == null) {
                            System.out.println("No admin in session, redirecting to login");
                            response.sendRedirect(request.getContextPath() + "/admin/login");
                            return false;
                        }
                        
                        System.out.println("Admin found in session: " + admin);
                        return true;
                    }
                }).addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/login");
    }
}