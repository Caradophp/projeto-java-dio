package br.com.dio.repository;

import br.com.dio.expcetion.AcountNotFoundException;
import br.com.dio.expcetion.PixInUseException;
import br.com.dio.model.AcountWallet;
import br.com.dio.model.Money;
import br.com.dio.model.MoneyAudit;
import br.com.dio.repository.CommonsRepository;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AccountRepository {

    private List<AcountWallet> acounts = new ArrayList<>();

    public AcountWallet create(final List<String> pix, final long initialFunds) {
        if (!acounts.isEmpty()) {
            var pixInUse = acounts.stream().flatMap(a -> a.getPix().stream()).toList();
            for (String s : pix) {
                if (pixInUse.contains(s)) {
                    throw new PixInUseException("Essa chave pix já está sendo usada");
                }
            }
        }
        var newAccount = new AcountWallet(initialFunds, pix);
        acounts.add(newAccount);
        return newAccount;

    }

    public void deposite(final String pix, final long fundsAmount) {
        var target = findByPix(pix);
        target.addMoney(fundsAmount, "deposito");
    }

    public long wuthdraw(final String pix, final long amount) {
        var source = findByPix(pix);
        CommonsRepository.checkFoundsForTransaction(source, amount);
        source.reduceMoney(amount);
        return amount;
    }

    public void transferMoney(final String sourcePix, final String targetPix, final long amount) {
        var source  = findByPix(sourcePix);
        CommonsRepository.checkFoundsForTransaction(source, amount);
        var targte = findByPix(targetPix);
        var message = "pix enviado de " + sourcePix + " para " + targetPix;
        targte.addMoney(source.reduceMoney(amount), source.getServiceType(), message);
    }

    public AcountWallet findByPix(final String pix) {
        return acounts.stream().filter(a -> a.getPix().contains(pix)).findFirst().orElseThrow(() -> new AcountNotFoundException("A conta a chave pix " + pix + " não existe"));
    }

    public List<AcountWallet> list() {
        return this.acounts;
    }

    public Map<OffsetDateTime, List<MoneyAudit>> getHIstory(final String pix) {
        var wallet = findByPix(pix);
        var audit = wallet.getFinancialTrasactions();
        return audit.stream().collect(Collectors
                .groupingBy(t -> t.createdAt().truncatedTo(ChronoUnit.SECONDS)));

    }

}
