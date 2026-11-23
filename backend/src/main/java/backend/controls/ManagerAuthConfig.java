package backend.controls;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Rejects /api/manager/** without a logged-in manager. Handlers read the id with
 * {@code @SessionAttribute(ManagerAuthConfig.MANAGER_ID) int managerId}.
 */
@Configuration
public class ManagerAuthConfig implements WebMvcConfigurer {

    public static final String MANAGER_ID = "managerId";

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(jakarta.servlet.http.HttpServletRequest request, HttpServletResponse response,
                    Object handler) {
                HttpSession session = request.getSession(false);
                if (session != null && session.getAttribute(MANAGER_ID) != null) {
                    return true;
                }
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }
        }).addPathPatterns("/api/manager/**");
    }
}
