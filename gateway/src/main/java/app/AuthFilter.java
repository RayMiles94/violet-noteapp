package app;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.security.MessageDigest;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Verifies the token and is the only source of the X-User header. */
@Component
public class AuthFilter extends OncePerRequestFilter {
    
    @Value("${app.secret}")
    String secret;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String user = verify(req.getHeader("Authorization"));
        boolean open = req.getRequestURI().startsWith("/api/auth/")
                || (req.getMethod().equals("GET") && !req.getRequestURI().equals("/api/users/me"));
        boolean badToken = req.getHeader("Authorization") != null && user == null;
        if (!open && user == null || badToken && !req.getRequestURI().startsWith("/api/auth/")) {
            res.sendError(401);
            return;
        }
        chain.doFilter(new HttpServletRequestWrapper(req) {
            @Override
            public String getHeader(String n) {
                return n.equalsIgnoreCase("X-User") ? user : super.getHeader(n);
            }

            @Override
            public Enumeration<String> getHeaders(String n) {
                if (!n.equalsIgnoreCase("X-User"))
                    return super.getHeaders(n);
                return Collections.enumeration(user == null ? List.of() : List.of(user));
            }

            @Override
            public Enumeration<String> getHeaderNames() {
                var names = new ArrayList<>(Collections.list(super.getHeaderNames()));
                names.removeIf(n -> n.equalsIgnoreCase("X-User"));
                if (user != null)
                    names.add("X-User");
                return Collections.enumeration(names);
            }
        }, res);
    }

    private String verify(String header) {
        try {
            var p = header.substring(7).split("\\.");
            var mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(), "HmacSHA256"));
            if (!MessageDigest.isEqual(mac.doFinal(p[0].getBytes()), Base64.getUrlDecoder().decode(p[1])))
                return null;
            var data = new String(Base64.getUrlDecoder().decode(p[0])).split(":");
            return Long.parseLong(data[1]) > System.currentTimeMillis() ? data[0] : null;
        } catch (Exception e) {
            return null;
        }
    }
}
