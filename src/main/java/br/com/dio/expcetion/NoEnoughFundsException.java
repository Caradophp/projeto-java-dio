package br.com.dio.expcetion;

public class NoEnoughFundsException extends RuntimeException {
    public NoEnoughFundsException(String message) {
        super(message);
    }
}
