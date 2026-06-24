package io.github.snwlee.accessbroker.token;

import io.github.snwlee.accessbroker.config.BrokerProperties;
import io.github.snwlee.accessbroker.domain.Grant;
import io.github.snwlee.accessbroker.domain.GrantRepository;
import java.util.Map;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/access")
public class TokenController {

    private final GrantRepository grants;
    private final TokenService tokenService;
    private final BrokerProperties props;

    public TokenController(
            GrantRepository grants, TokenService tokenService, BrokerProperties props) {
        this.grants = grants;
        this.tokenService = tokenService;
        this.props = props;
    }

    /** Issue a fresh short-lived kubeconfig for an existing grant's ServiceAccount. */
    @PostMapping("/{id}/kubeconfig")
    public Map<String, String> kubeconfig(@PathVariable Long id) {
        Grant g = grants.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("grant not found: " + id));
        String token = tokenService.issueToken(
                g.getNamespace(), g.getServiceAccount(), props.getDefaultTtlSeconds());
        String kubeconfig = TokenService.kubeconfig(
                tokenService.serverUrl(), g.getNamespace(), g.getServiceAccount(), token);
        return Map.of("kubeconfig", kubeconfig);
    }
}
