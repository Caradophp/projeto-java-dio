package br.com.dio.model;

import lombok.Getter;

import java.util.List;

@Getter
public class AcountWallet extends Wallet {

    private final List<String> pix;

    public AcountWallet(final List<String> pix) {
        super(BankService.ACCOUNT);
        this.pix = pix;
    }

    public AcountWallet(final long amount, List<String> pix) {
        super(BankService.ACCOUNT);
        this.pix = pix;
        addMoney(amount, "O valor de criação da conta");
    }

    public void addMoney(final long amount, final String description) {
        var money = genereteMoney(amount, description);
        this.money.addAll(money);
    }

    @Override
    public String toString() {
        return super.toString() + "AcountWallet{" +
                "pix=" + pix +
                '}';
    }
}
