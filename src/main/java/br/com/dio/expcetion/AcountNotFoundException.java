package br.com.dio.expcetion;

public class AcountNotFoundException extends RuntimeException {
    public AcountNotFoundException(String message) {
        super(message);
    }
}
