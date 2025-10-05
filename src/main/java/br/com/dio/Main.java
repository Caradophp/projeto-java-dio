package br.com.dio;

import br.com.dio.expcetion.AcountNotFoundException;
import br.com.dio.expcetion.NoEnoughFundsException;
import br.com.dio.model.AcountWallet;
import br.com.dio.repository.AccountRepository;
import br.com.dio.repository.InvestmentRepository;

import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Main {

    private final static AccountRepository accountRepository = new AccountRepository();
    private final static InvestmentRepository investmentRepository = new InvestmentRepository();

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Olá seja bem vindo ao DIO Bank");

        while (true) {
            System.out.println("Selecione a operação desejada");
            System.out.println("1 - criar uma conta");
            System.out.println("2 - Criar um investimento");
            System.out.println("3 - Fazer um investimento");
            System.out.println("4 - depositar na conta");
            System.out.println("5 - Sacar da conta");
            System.out.println("6 - transferência entre contas");
            System.out.println("7 - Investir");
            System.out.println("8 - Sacar da investimento");
            System.out.println("9 - Listar contas");
            System.out.println("10 - listar investimentos");
            System.out.println("11 - listar carteiras de investimentos");
            System.out.println("12 - Atualizar investimentos");
            System.out.println("13 - Historico de conta");
            System.out.println("14 - Sair");
            var option = scanner.nextInt();

            switch (option) {
                case 1 -> createAccount();
                case 2 -> createInvestment();
                case 3 -> createWalletInvestment();
                case 4 -> deposit();
                case 5 -> withdraw();
                case 6 -> transferToAccount();
                case 7 -> incInvestment();
                case 8 -> rescueInvestment();
                case 9 -> accountRepository.list().forEach(System.out::println);
                case 10 -> investmentRepository.list().forEach(System.out::println);
                case 11 -> investmentRepository.listWallets().forEach(System.out::println);
                case 12 -> {
                    investmentRepository.updateAmount();
                    System.out.println("Investimentos reajustados");
                }
                case 13 -> checkHistoery();
                case 14 -> System.exit(0);
                default -> System.out.println("Opção inválida");
            }
        }
    }

    public static void createAccount() {
        System.out.println("Informe as chaves pix separadas por ;");
        var pix = Arrays.stream(scanner.next().split(";")).toList();
        System.out.println("Informe o valor inicial de depósito");
        var amount = scanner.nextLong();
        var wallet = accountRepository.create(pix, amount);
        System.out.println("Conta criada " + wallet);
    }

    public static void createInvestment() {
        System.out.println("Informe a taxa do investimento");
        var tax = scanner.nextInt();
        System.out.println("Informe o valor inicial de investimento");
        var amount = scanner.nextLong();
        var investment = investmentRepository.investmentCreate(tax, amount);
        System.out.println("Investimento feito " + investment);
    }

    private static void withdraw() {
        System.out.println("Informe as chave pix da conta para deposito: ");
        var pix = scanner.next();
        System.out.println("Informe o valor que será depositado");
        var amount = scanner.nextLong();
        try {
            accountRepository.wuthdraw(pix, amount);
        } catch (AcountNotFoundException | NoEnoughFundsException ex) {
            System.out.println(ex.getMessage());
        }

    }

    private static void deposit() {
        System.out.println("Informe as chave pix da conta para deposito: ");
        var pix = scanner.next();
        System.out.println("Informe o valor que será depositado");
        var amount = scanner.nextLong();
        try {
            accountRepository.deposite(pix, amount);
        } catch (AcountNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private static void transferToAccount() {
        System.out.println("Informe as chave pix da conta de origem: ");
        var source = scanner.next();
        System.out.println("Informe as chave pix da conta de destino: ");
        var target = scanner.next();
        System.out.println("Informe o valor que será transferido: ");
        var amount = scanner.nextLong();
        try {
            accountRepository.transferMoney(source, target, amount);
        } catch (AcountNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private  static void createWalletInvestment() {
        System.out.println("Informe as chave pix da conta: ");
        var source = scanner.next();
        var wallet = accountRepository.findByPix(source);
        System.out.println("Informe o id do investimento: ");
        var investmentId = scanner.nextInt();
        var investmentWallet = investmentRepository.initInvestment(wallet, investmentId);
        System.out.println("Conta de investimento criada" + investmentWallet);
    }

    private  static void incInvestment() {
        System.out.println("Informe as chave pix da conta para investimento: ");
        var pix = scanner.next();
        System.out.println("Informe o valor que será investido");
        var amount = scanner.nextLong();
        try {
            investmentRepository.deposit(pix, amount);
        } catch (AcountNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private static void rescueInvestment() {
        System.out.println("Informe as chave pix da conta para resgate do investimento: ");
        var pix = scanner.next();
        System.out.println("Informe o valor que será depositado");
        var amount = scanner.nextLong();
        try {
            investmentRepository.withdraw(pix, amount);
        } catch (AcountNotFoundException | NoEnoughFundsException ex) {
            System.out.println(ex.getMessage());
        }

    }

    private static void checkHistoery() {
        System.out.println("Informe as chave pix da conta para verificar o extrato: ");
        var pix = scanner.next();
        try {
           var sortedHistory = accountRepository.getHIstory(pix);
           sortedHistory.forEach((k, v) -> {
               System.out.println(k.format(DateTimeFormatter.ISO_DATE_TIME));
               System.out.println(v.getFirst().transactionId());
               System.out.println(v.getFirst().description());
               System.out.println(v.size());
           });
        } catch (AcountNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

}
