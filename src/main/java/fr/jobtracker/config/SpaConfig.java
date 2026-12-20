package fr.jobtracker.config;

import java.io.IOException;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * Serves the React build from {@code classpath:/static/}. A GET that matches neither an API route nor an
 * existing static file returns {@code index.html} so that client-side routes survive a reload.
 * {@code /api/**} is never rewritten: an unknown API path ends as a 404 {@code ApiError}.
 */
@Configuration
public class SpaConfig implements WebMvcConfigurer {

    private static final String STATIC_LOCATION = "classpath:/static/";
    private static final String INDEX = "index.html";

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("forward:/" + INDEX);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations(STATIC_LOCATION)
                .resourceChain(false)
                .addResolver(new SpaFallbackResolver());
    }

    static class SpaFallbackResolver extends PathResourceResolver {

        @Override
        protected Resource getResource(String resourcePath, Resource location) throws IOException {
            Resource requested = super.getResource(resourcePath, location);
            if (requested != null || isApiPath(resourcePath)) {
                return requested;
            }
            Resource index = location.createRelative(INDEX);
            return index.isReadable() ? index : null;
        }

        private static boolean isApiPath(String resourcePath) {
            return resourcePath.equals("api") || resourcePath.startsWith("api/");
        }
    }
}
