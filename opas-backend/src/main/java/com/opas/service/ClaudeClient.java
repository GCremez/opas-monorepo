package com.opas.service;

import com.anthropic.client.AnthropicClient;
import com.anthropic.core.JsonValue;
import com.anthropic.models.beta.messages.BetaMessage;
import com.anthropic.models.beta.messages.BetaStopReason;
import com.anthropic.models.beta.messages.BetaTextBlock;
import com.anthropic.models.beta.messages.MessageCreateParams;
import com.opas.config.ClaudeConfig;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Single place the app talks to Claude. Decode and draft-letter generation both send one
 * prompt and read back text, so that's all this exposes.
 *
 * <p>No temperature is sent and thinking is left at the model default: current models
 * reject non-default sampling parameters and return thinking blocks, which are skipped
 * here — only text blocks make up the reply.
 *
 * <p>Refusals: on the Anthropic API, Anthropic retries a declined request on another model
 * (server-side fallback). Bedrock has no server-side fallback, so there a refused request
 * is retried once on {@code opas.ai.fallback-model}.
 */
@Service
public class ClaudeClient {

    private static final Logger log = LoggerFactory.getLogger(ClaudeClient.class);

    /** Server-side refusal fallback: Anthropic retries a declined request on another model. */
    private static final String FALLBACK_BETA = "server-side-fallback-2026-07-01";
    /** Bedrock model IDs carry this provider prefix. */
    private static final String BEDROCK_PREFIX = "anthropic.";

    public record Reply(String text, String model, long inputTokens, long outputTokens) {
    }

    private final AnthropicClient client;
    private final boolean bedrock;
    private final String model;
    private final String fallbackModel;
    private final long maxTokens;
    private final boolean refusalFallback;

    public ClaudeClient(AnthropicClient client,
            @Value("${opas.ai.provider:anthropic}") String provider,
            @Value("${opas.ai.model}") String model,
            @Value("${opas.ai.fallback-model:claude-sonnet-5}") String fallbackModel,
            @Value("${opas.ai.max-tokens}") long maxTokens,
            @Value("${opas.ai.refusal-fallback:true}") boolean refusalFallback) {
        this.client = client;
        this.bedrock = ClaudeConfig.BEDROCK.equals(provider);
        this.model = modelId(model);
        this.fallbackModel = fallbackModel == null || fallbackModel.isBlank() ? null : modelId(fallbackModel);
        this.maxTokens = maxTokens;
        this.refusalFallback = refusalFallback;
    }

    private String modelId(String id) {
        return bedrock && !id.startsWith(BEDROCK_PREFIX) ? BEDROCK_PREFIX + id : id;
    }

    public String model() {
        return model;
    }

    public Reply complete(String prompt) {
        return complete(null, prompt);
    }

    /**
     * {@code system} holds Opas's own rules; {@code prompt} holds the task and the user's
     * document. Rules in the system prompt weigh more than anything a letter says, which
     * is the point: a letter must not be able to rewrite them.
     */
    public Reply complete(@org.springframework.lang.Nullable String system, String prompt) {
        return complete(system, prompt, maxTokens);
    }

    /**
     * As {@link #complete(String, String)}, with its own output cap. A reply draft is a
     * single letter and runs while the app waits on the open request, so it gets a much
     * smaller cap than a decode: the cap bounds how long the model can keep writing.
     */
    public Reply complete(@org.springframework.lang.Nullable String system, String prompt, long maxTokens) {
        BetaMessage message = send(system, prompt, model, refusalFallback && !bedrock, maxTokens);
        if (isRefusal(message) && bedrock && refusalFallback && fallbackModel != null) {
            log.info("Claude declined on {}; retrying once on {}", model, fallbackModel);
            message = send(system, prompt, fallbackModel, false, maxTokens);
        }

        BetaStopReason stop = message.stopReason().orElse(null);
        if (BetaStopReason.REFUSAL.equals(stop)) {
            throw new ClaudeRefusalException("Claude declined to process this document");
        }
        if (BetaStopReason.MAX_TOKENS.equals(stop)) {
            log.warn("Claude reply hit max_tokens ({}); the output may be cut off", maxTokens);
        }
        String text = message.content().stream()
                .flatMap(block -> block.text().stream())
                .map(BetaTextBlock::text)
                .collect(Collectors.joining());
        // With a fallback the answer can come from a different model than requested.
        return new Reply(text, message.model().asString(), message.usage().inputTokens(),
                message.usage().outputTokens());
    }

    private BetaMessage send(@org.springframework.lang.Nullable String system, String prompt, String modelId,
            boolean serverSideFallback, long maxTokens) {
        var params = MessageCreateParams.builder()
                .model(modelId)
                .maxTokens(maxTokens)
                .addUserMessage(prompt);
        if (system != null && !system.isBlank()) {
            params.system(system);
        }
        if (serverSideFallback) {
            // "default" lets the API pick the fallback model by refusal category, so there's
            // no model list to maintain here.
            params.addBeta(FALLBACK_BETA).putAdditionalBodyProperty("fallbacks", JsonValue.from("default"));
        }
        return client.beta().messages().create(params.build());
    }

    private static boolean isRefusal(BetaMessage message) {
        return BetaStopReason.REFUSAL.equals(message.stopReason().orElse(null));
    }
}
