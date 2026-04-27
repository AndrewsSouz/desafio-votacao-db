package com.desafiovotacao.integration.cpf;

import org.springframework.stereotype.Component;

@Component
public class FakeCpfEligibilityClient implements CpfEligibilityClient {

    private static final int CPF_LENGTH = 11;
    private static final String UNABLE_TO_VOTE_SUFFIX = "0";

    @Override
    public CpfEligibilityResult check(String cpf) {
        if (cpf == null || cpf.length() != CPF_LENGTH || !cpf.chars().allMatch(Character::isDigit)) {
            return CpfEligibilityResult.INVALID;
        }

        if (cpf.endsWith(UNABLE_TO_VOTE_SUFFIX)) {
            return CpfEligibilityResult.UNABLE_TO_VOTE;
        }

        return CpfEligibilityResult.ABLE_TO_VOTE;
    }
}
