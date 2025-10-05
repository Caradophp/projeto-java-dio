package br.com.dio.expcetion;

public class AccountWithInvestmentsException extends RuntimeException {
    public AccountWithInvestmentsException(String message) {
        super(message);
    }
}
