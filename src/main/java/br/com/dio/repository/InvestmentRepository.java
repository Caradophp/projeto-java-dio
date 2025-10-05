package br.com.dio.repository;

import br.com.dio.expcetion.AccountWithInvestmentsException;
import br.com.dio.expcetion.InvestmentNotFoundException;
import br.com.dio.expcetion.WalletNotFoundException;
import br.com.dio.model.AcountWallet;
import br.com.dio.model.Investment;
import br.com.dio.model.InvestmentWallet;

import java.util.ArrayList;
import java.util.List;

public class InvestmentRepository {

    private long nextId = 0;
    private final List<Investment> investments = new ArrayList<>();
    private final List<InvestmentWallet> wallets = new ArrayList<>();

    public Investment investmentCreate(final long tax, final long initialFunds) {
        this.nextId++;
        var investment = new Investment(this.nextId, tax, initialFunds);
        investments.add(investment);
        return investment;
    }

    public InvestmentWallet initInvestment(final AcountWallet acount, final long id) {
        if (!wallets.isEmpty()) {
            var accountInUse = wallets.stream().map(InvestmentWallet::getAccount).toList();
            if (accountInUse.contains(acount)) {
                throw new AccountWithInvestmentsException("Essa conta já está sendo usada");
            }
        }

        var investment = findById(id);
        CommonsRepository.checkFoundsForTransaction(acount, investment.initialFounds());
        var wallet = new InvestmentWallet(investment, acount, investment.initialFounds());
        wallets.add(wallet);
        return wallet;
    }

    public InvestmentWallet deposit(final String pix, final long funds) {
        var wallet = findWalletByAccount(pix);
        wallet.addMoney(wallet.getAccount().reduceMoney(funds), wallet.getServiceType(), "Investimento");
        return wallet;
    }

    public InvestmentWallet withdraw(final String pix, final long funds) {
        var wallet = findWalletByAccount(pix);
        CommonsRepository.checkFoundsForTransaction(wallet, funds);
        wallet.getAccount().addMoney(wallet.reduceMoney(funds), wallet.getServiceType(), "Saque de investimentos");
        if (wallet.getFunds() == 0) {
            wallets.remove(wallet);
        }

        return wallet;
    }

    public void updateAmount() {
        wallets.forEach(w -> w.updateAmount(w.getInvestment().tax()));
    }

    public Investment findById(final long id) {
        return investments.stream()
                .filter(i -> i.id() == id)
                .findFirst()
                .orElseThrow(
                        () -> new InvestmentNotFoundException("Esse investimento nõ foi encontrado")
                );
    }

    public InvestmentWallet findWalletByAccount(final String pix) {
        return wallets.stream()
                .filter(w -> w.getAccount().getPix().contains(pix))
                .findFirst()
                .orElseThrow(
                        () -> new WalletNotFoundException("A carteira não foi encontrada")
                );
    }

    public List<InvestmentWallet> listWallets() {
        return this.wallets;
    }

    public List<Investment> list() {
        return this.investments;
    }
}
