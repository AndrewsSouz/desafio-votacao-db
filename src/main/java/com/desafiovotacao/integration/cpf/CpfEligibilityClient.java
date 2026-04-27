package com.desafiovotacao.integration.cpf;

public interface CpfEligibilityClient {

    CpfEligibilityResult check(String cpf);
}
