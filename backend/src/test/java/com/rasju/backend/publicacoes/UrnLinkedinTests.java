package com.rasju.backend.publicacoes;

import static org.assertj.core.api.Assertions.assertThat;

import com.rasju.backend.publicacoes.application.UrnLinkedin;
import org.junit.jupiter.api.Test;

class UrnLinkedinTests {

    @Test
    void extraiOUrnDoLinkCodificado() {
        assertThat(UrnLinkedin.extrairDoLink(
                "https://www.linkedin.com/feed/update/urn%3Ali%3Aactivity%3A7507158867601027072"))
                .contains("urn:li:activity:7507158867601027072");
    }

    @Test
    void reconheceUgcPostEShare() {
        assertThat(UrnLinkedin.extrairDoLink("https://www.linkedin.com/feed/update/urn:li:ugcPost:123"))
                .contains("urn:li:ugcPost:123");
        assertThat(UrnLinkedin.extrairDoLink("https://www.linkedin.com/feed/update/urn%3Ali%3Ashare%3A9"))
                .contains("urn:li:share:9");
    }

    @Test
    void linkSemIdentificadorNaoTemUrn() {
        assertThat(UrnLinkedin.extrairDoLink("https://www.linkedin.com/in/alguem")).isEmpty();
        assertThat(UrnLinkedin.extrairDoLink(null)).isEmpty();
    }
}
