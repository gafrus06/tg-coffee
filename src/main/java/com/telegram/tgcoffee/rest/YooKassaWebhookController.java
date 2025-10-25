package com.telegram.tgcoffee.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.telegram.tgcoffee.bot.CoffeeBot;
import com.telegram.tgcoffee.manager.payment.PaymentManager;
import com.telegram.tgcoffee.service.PaymentServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("${yookassa.webhook-path:/payments/yookassa/webhook}")
public class YooKassaWebhookController {
    private final ObjectMapper om = new ObjectMapper();
    private final PaymentServiceImpl paymentService;
    private final PaymentManager paymentManager;
    private final CoffeeBot coffeeBot;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public void webhook(@RequestBody String body) throws Exception {
        log.info("YooKassa webhook RAW: {}", body); // <— добавь это
        JsonNode root = om.readTree(body);
        String event = root.hasNonNull("event") ? root.get("event").asText() : null;
        JsonNode obj = root.get("object");

        log.info("YooKassa webhook event: {}", event);

        if ("payment.succeeded".equals(event)) {
            String providerPaymentId = obj.get("id").asText();
            Long chatId = obj.has("metadata") && obj.get("metadata").has("chatId")
                    ? obj.get("metadata").get("chatId").asLong()
                    : null;

            paymentService.markSucceededByProviderId(providerPaymentId);

            if (chatId != null) {
                paymentManager.sendSuccessToUser(chatId, coffeeBot);
            } else {
                log.warn("No chatId in metadata, skip notify");
            }
        } else {
            log.info("Ignore event: {}", event);
        }
    }
}
