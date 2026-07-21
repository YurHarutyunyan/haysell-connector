package vapestore.haysellconnector.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Haysell sends Content-Type: application/x-www-form-urlencoded with a plain JSON body
 * (confirmed live, see INFO/haysell-integration.md). Two things break on that combination:
 * Tomcat eagerly consumes the body into request parameters the moment anything calls
 * getParameter*(), and Spring's ServletServerHttpRequest.getBody() has a special case that
 * reconstructs the body from getParameterMap() instead of the raw stream for any form-urlencoded
 * POST — so overriding getInputStream() alone isn't enough. This filter caches the raw bytes
 * before Tomcat can consume them, and reports the content type as JSON so Spring's form-post
 * special case never triggers and just reads the cached bytes normally.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RawBodyCachingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        filterChain.doFilter(new CachedBodyRequestWrapper(request), response);
    }

    private static class CachedBodyRequestWrapper extends HttpServletRequestWrapper {
        private final byte[] cachedBody;

        CachedBodyRequestWrapper(HttpServletRequest request) throws IOException {
            super(request);
            this.cachedBody = request.getInputStream().readAllBytes();
        }

        @Override
        public String getContentType() {
            return "application/json";
        }

        @Override
        public ServletInputStream getInputStream() {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(cachedBody);
            return new ServletInputStream() {
                @Override
                public int read() {
                    return byteArrayInputStream.read();
                }

                @Override
                public boolean isFinished() {
                    return byteArrayInputStream.available() == 0;
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(ReadListener readListener) {
                }
            };
        }

        @Override
        public BufferedReader getReader() {
            return new BufferedReader(new InputStreamReader(getInputStream()));
        }
    }
}
