package fr.coupdepouce.back.config;

import fr.coupdepouce.back.exceptions.TooManyRequestsException;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static java.time.Duration.ofMinutes;

@Component
public class ReservationRateLimitFilter extends OncePerRequestFilter {
    private final long ipRequestsPerMinute;
    private final HandlerExceptionResolver handlerExceptionResolver;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public ReservationRateLimitFilter(@Value("${app.anti-spam.ip-requests-per-minute}") long ipRequestsPerMinute,
                                      @Qualifier("handlerExceptionResolver") HandlerExceptionResolver handlerExceptionResolver) {
        this.ipRequestsPerMinute = ipRequestsPerMinute;
        this.handlerExceptionResolver = handlerExceptionResolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String ip = request.getRemoteAddr();
        Bucket bucket = buckets.computeIfAbsent(ip, key -> newBucket());

        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
            return;
        }
        handlerExceptionResolver.resolveException(request, response, null,
            new TooManyRequestsException("Trop de demandes de réservation depuis votre connexion. Réessayez dans quelques minutes."));
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        boolean isReservationPath = "/api/reservations".equals(request.getRequestURI());
        boolean isPost = "POST".equals(request.getMethod());
        return !(isReservationPath && isPost);
    }

    private Bucket newBucket() {
        return Bucket.builder().addLimit(limit -> limit.capacity(ipRequestsPerMinute).refillGreedy(ipRequestsPerMinute, ofMinutes(1))).build();
    }

}
