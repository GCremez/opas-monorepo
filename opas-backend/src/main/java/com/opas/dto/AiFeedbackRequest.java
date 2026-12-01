package com.opas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * A report about one AI answer. {@code target} is which output (the explanation or a
 * reply draft), {@code reason} one of the fixed choices the app shows. The comment is the
 * person's own words, never letter text.
 */
public record AiFeedbackRequest(
        @NotBlank @Pattern(regexp = "decode|draft", message = "unsupported target") String target,
        @NotBlank @Pattern(regexp = "incorrect|offensive|unsafe|other", message = "unsupported reason") String reason,
        @Size(max = 500) String comment) {
}
