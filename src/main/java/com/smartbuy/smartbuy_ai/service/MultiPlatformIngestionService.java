package com.smartbuy.smartbuy_ai.service;

import org.springframework.cache.annotation.CacheEvict;
import com.smartbuy.smartbuy_ai.model.PlatformListing;
import com.smartbuy.smartbuy_ai.model.Product;
import com.smartbuy.smartbuy_ai.repository.PlatformListingRepository;
import com.smartbuy.smartbuy_ai.repository.PriceHistoryRepository;
import com.smartbuy.smartbuy_ai.repository.ProductRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MultiPlatformIngestionService {

    private static final Pattern PRICE_PATTERN = Pattern.compile("([0-9]{1,3}(?:,[0-9]{2,3})*(?:\\.[0-9]{1,2})?)");
    
    

    private final ProductRepository productRepository;
    private final PlatformListingRepository listingRepository;
    private final PriceHistoryRepository priceHistoryRepository;
    private final AffiliateUrlRewriter affiliateUrlRewriter;
    private final PurchasingAutomationService automationService;

    public MultiPlatformIngestionService(
            ProductRepository productRepository,
            PlatformListingRepository listingRepository,
            PriceHistoryRepository priceHistoryRepository,
            AffiliateUrlRewriter affiliateUrlRewriter,
            PurchasingAutomationService automationService) {
        this.productRepository = productRepository;
        this.listingRepository = listingRepository;
        this.priceHistoryRepository = priceHistoryRepository;
        this.affiliateUrlRewriter = affiliateUrlRewriter;
        this.automationService = automationService;
    }

    @CacheEvict(value = "productHistory", allEntries = true)
    @Transactional
    public PlatformListing ingestListing(
            String productId,
            String rawUrl,
            String sku,
            BigDecimal manualPriceFallback,
            BigDecimal shippingCost,
            BigDecimal estimatedTax) {

        String merchant = affiliateUrlRewriter.detectMerchant(rawUrl);
        String affiliateUrl = affiliateUrlRewriter.rewrite(rawUrl);

        String scrapedTitle = null;
        String scrapedImage = null;
        BigDecimal scrapedPrice = null;

        try {
            Document doc = Jsoup.connect(rawUrl)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36")
                    .timeout(6000)
                    .get();

            scrapedTitle = doc.selectFirst("meta[property=og:title]") != null
                    ? doc.selectFirst("meta[property=og:title]").attr("content")
                    : doc.title();

            scrapedImage = doc.selectFirst("meta[property=og:image]") != null
                    ? doc.selectFirst("meta[property=og:image]").attr("content")
                    : null;

            scrapedPrice = extractPriceFromDocument(doc);
        } catch (Exception ignored) {
            // Fallback to caller-supplied price when live scraping is blocked or offline
        }

        BigDecimal effectivePrice = scrapedPrice != null ? scrapedPrice : manualPriceFallback;
        if (effectivePrice == null) {
            throw new IllegalArgumentException("Could not determine product price from page; provide a fallback price.");
        }

        String resolvedSku = (sku != null && !sku.isBlank()) ? sku.trim() : "DEFAULT-" + merchant;

        Product product = productRepository.findById(productId).orElseGet(Product::new);
        product.setId(productId);
        if (scrapedTitle != null && !scrapedTitle.isBlank()) {
            product.setCanonicalTitle(scrapedTitle.trim());
        } else if (product.getCanonicalTitle() == null) {
            product.setCanonicalTitle("Product " + productId);
        }
        if (scrapedImage != null && !scrapedImage.isBlank()) {
            product.setImageUrl(scrapedImage.trim());
        }
        product.setUpdatedAt(Instant.now());
        productRepository.save(product);

        PlatformListing listing = listingRepository
                .findByProductIdAndMerchantNameAndPlatformSku(productId, merchant, resolvedSku)
                .orElseGet(PlatformListing::new);

        listing.setProduct(product);
        listing.setMerchantName(merchant);
        listing.setPlatformSku(resolvedSku);
        listing.setProductUrl(affiliateUrl);
        listing.setCurrentPrice(effectivePrice);
        listing.setCurrency("INR");
        listing.setShippingCost(shippingCost != null ? shippingCost : BigDecimal.ZERO);
        listing.setEstimatedTax(estimatedTax != null ? estimatedTax : BigDecimal.ZERO);
        listing.setInStock(Boolean.TRUE);
        listing.setLastScrapedAt(Instant.now());

        PlatformListing saved = listingRepository.save(listing);
        priceHistoryRepository.recordPrice(productId, merchant, effectivePrice, "INR");
        automationService.evaluateListingUpdate(saved);
        return saved;
    }

    private BigDecimal extractPriceFromDocument(Document doc) {
        String[] selectors = {
            "meta[property=product:price:amount]",
            ".a-price .a-offscreen",
            "._30jeq3",
            "[data-testid=price]"
        };
        for (String selector : selectors) {
            var el = doc.selectFirst(selector);
            if (el != null) {
                String raw = el.hasAttr("content") ? el.attr("content") : el.text();
                Matcher matcher = PRICE_PATTERN.matcher(raw);
                if (matcher.find()) {
                    return new BigDecimal(matcher.group(1).replace(",", ""));
                }
            }
        }
        return null;
    }
}