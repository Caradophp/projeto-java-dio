package br.com.dio.model;

import lombok.Getter;
import lombok.ToString;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

@Getter
public class InvestmentWallet extends Wallet {

    private final Investment investment;
    private final AcountWallet account;


    public InvestmentWallet(Investment investment, AcountWallet account, final long amount) {
        super(BankService.INVESTMENT);
        this.investment = investment;
        this.account = account;
        addMoney(account.reduceMoney(amount), getServiceType(), "Invertimento");
    }

    public void updateAmount(final long percente) {
        var amount = getFunds() * percente / 100;
        var history = new MoneyAudit(UUID.randomUUID(), getServiceType(), "Rendimentos", OffsetDateTime.now());
        var money = Stream.generate(() -> new Money(history)).limit(amount).toList();
        this.money.addAll(money);
    }

    @Override
    public String toString() {
        return super.toString() + "InvestmentWallet{" +
                "investment=" + investment +
                ", account=" + account +
                '}';
    }
}
