package com.desafiovotacao.integration.cpf;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FakeCpfEligibilityClientTests {

    private final CpfEligibilityClient client = new FakeCpfEligibilityClient();

    @Test
    void returnsInvalidForMalformedCpf() {
        assertThat(client.check("123")).isEqualTo(CpfEligibilityResult.INVALID);
        assertThat(client.check("1234567890A")).isEqualTo(CpfEligibilityResult.INVALID);
        assertThat(client.check(null)).isEqualTo(CpfEligibilityResult.INVALID);
    }

    @Test
    void returnsUnableToVoteForCpfEndingWithZero() {
        assertThat(client.check("12345678900")).isEqualTo(CpfEligibilityResult.UNABLE_TO_VOTE);
    }

    @Test
    void returnsAbleToVoteForValidCpfNotEndingWithZero() {
        assertThat(client.check("12345678901")).isEqualTo(CpfEligibilityResult.ABLE_TO_VOTE);
    }
}
