package com.aio.plate.controller;

import com.aio.plate.model.User;
import com.aio.plate.service.ApiException;
import com.aio.plate.service.AuthService;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Fills a controller's {@code User}, {@code Owner} or {@code ExciseOfficer} parameter with the
 * signed-in user. Asking for a subclass refuses every other role.
 */
public class CurrentUserResolver implements HandlerMethodArgumentResolver {

    private static final String PREFIX = "Bearer ";

    private final AuthService auth;

    public CurrentUserResolver(AuthService auth) {
        this.auth = auth;
    }

    /** Returns the token of an "Authorization: Bearer ..." header, or null. */
    static String tokenFrom(String header) {
        boolean hasToken = header != null && header.startsWith(PREFIX);
        return hasToken ? header.substring(PREFIX.length()) : null;
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return User.class.isAssignableFrom(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer container,
            NativeWebRequest request,
            WebDataBinderFactory binderFactory) {
        User user = auth.userFor(tokenFrom(request.getHeader(HttpHeaders.AUTHORIZATION)));
        if (!parameter.getParameterType().isInstance(user)) {
            throw ApiException.forbidden("Your role cannot do this");
        }
        return user;
    }
}
