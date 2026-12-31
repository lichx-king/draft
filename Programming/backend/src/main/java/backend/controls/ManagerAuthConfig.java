package backend.controls;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import jakarta.servlet.http.HttpServletResponse;

/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. Configures the /api/manager/** guard and exposes the PasswordEncoder bean while
 *     delegating session attribute inspection to ManagerSessionManager.
 *   - DIP: Conforms. Publishes PasswordEncoder as an abstraction for AuthController.
 */
/*
 * Coupling:
 *   - ManagerSessionManager: Data coupling. Delegates session authentication check.
 *   - AddProductController, UpdateProductController, DeleteProductController: Data/Constant reference
 *     to MANAGER_ID for Spring @SessionAttribute binding.
 * Cohesion: Functional. Configures Product Manager authentication infrastructure.
 */
/**
 * Rejects /api/manager/** without a logged-in manager and provides the PasswordEncoder bean.
 * Handlers read the id with {@code @SessionAttribute(ManagerAuthConfig.MANAGER_ID) int managerId}.
 */
@Configuration
public class ManagerAuthConfig implements WebMvcConfigurer {

    public static final String MANAGER_ID = "managerId";

    private final ManagerSessionManager sessionManager;

    public ManagerAuthConfig(ManagerSessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(jakarta.servlet.http.HttpServletRequest request, HttpServletResponse response,
                    Object handler) {
                if (sessionManager.isAuthenticated(request.getSession(false))) {
                    return true;
                }
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }
        }).addPathPatterns("/api/manager/**");
    }
}
