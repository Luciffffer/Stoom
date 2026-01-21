package be.kdg.ipj3.anticorruptionlayer.infrastructure.config;

import feign.RequestInterceptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.*;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;

import java.util.Collections;

@Configuration
public class OAuth2FeignConfig {

    private final Logger log = LoggerFactory.getLogger(OAuth2FeignConfig.class);

    @Bean
    public RequestInterceptor oauth2FeignRequestInterceptor(
            OAuth2AuthorizedClientManager authorizedClientManager
    ) {
        return requestTemplate -> {
            Authentication principal =
                    new UsernamePasswordAuthenticationToken("anti-corruption-layer", null, Collections.emptyList());

            OAuth2AuthorizeRequest authorizeRequest = OAuth2AuthorizeRequest
                    .withClientRegistrationId("keycloak")
                    .principal(principal)
                    .build();

            OAuth2AuthorizedClient authorizedClient = null;
            try {
                authorizedClient = authorizedClientManager.authorize(authorizeRequest);
            } catch (Exception e) {
                log.warn("Failed to authorize OAuth2 client: {}", e.toString());
                log.debug("OAuth2 authorize exception:", e);
            }

            if (authorizedClient == null || authorizedClient.getAccessToken() == null) {
                log.warn("No OAuth2 authorized client or access token available for clientRegistrationId='keycloak'");
                return;
            }

            String tokenValue = authorizedClient.getAccessToken().getTokenValue();
            log.debug("Obtained access token (masked): {}***", tokenValue != null && tokenValue.length() > 6 ? tokenValue.substring(0, 6) : tokenValue);
            requestTemplate.header("Authorization", "Bearer " + tokenValue);
        };
    }

    @Bean
    public OAuth2AuthorizedClientManager authorizedClientManager(
            ClientRegistrationRepository clientRegistrationRepository,
            OAuth2AuthorizedClientService authorizedClientService
    ) {
        OAuth2AuthorizedClientProvider authorizedClientProvider =
                OAuth2AuthorizedClientProviderBuilder.builder()
                        .clientCredentials()
                        .build();

        AuthorizedClientServiceOAuth2AuthorizedClientManager authorizedClientManager =
                new AuthorizedClientServiceOAuth2AuthorizedClientManager(
                        clientRegistrationRepository,
                        authorizedClientService
                );
        authorizedClientManager.setAuthorizedClientProvider(authorizedClientProvider);

        return authorizedClientManager;
    }

}
