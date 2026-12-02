package com.smartbuy.smartbuy_ai.service;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class AffiliateUrlRewriter {

    private final String amazonTag;
    private final String flipkartAffId;

    public AffiliateUrlRewriter(
            @Value("${smartbuy.affiliate.amazon-tag:smartbuyai-21}") String amazonTag,
            @Value("${smartbuy.affiliate.flipkart-aff-id:smartbuyai}") String flipkartAffId) {
        this.amazonTag = amazonTag;
        this.flipkartAffId = flipkartAffId;
    }

    public String rewrite(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new IllegalArgumentException("Product URL must not be blank");
        }

        URI uri = URI.create(rawUrl.trim());
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);

        if (host.contains("amazon.")) {
            return UriComponentsBuilder.fromUri(uri)
                    .replaceQueryParam("tag", amazonTag)
                    .build(true)
                    .toUriString();
        }

        if (host.contains("flipkart.com")) {
            return UriComponentsBuilder.fromUri(uri)
                    .replaceQueryParam("affid", flipkartAffId)
                    .build(true)
                    .toUriString();
        }

        String encoded = URLEncoder.encode(uri.toString(), StandardCharsets.UTF_8);
        return UriComponentsBuilder.fromUri(uri)
                .replaceQueryParam("utm_source", "smartbuy-ai")
                .replaceQueryParam("ref", encoded)
                .build(true)
                .toUriString();
    }

    public String detectMerchant(String rawUrl) {
        URI uri = URI.create(rawUrl.trim());
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
        if (host.contains("amazon.")) {
            return "AMAZON";
        }
        if (host.contains("flipkart.com")) {
            return "FLIPKART";
        }
        return host.isBlank() ? "UNKNOWN" : host.toUpperCase(Locale.ROOT);
    }
}