import Account.*;
import accounts.AccountCreationService.AccountRequest;
import accounts.AccountCreationService;
import accounts.AccountXmlService;
import accounts.services.BankAccountService;
import accounts.services.StatementService;
import accounts.services.decorators.BankAccountWithLoggerAndTimeLoggerService;
import accounts.services.decorators.BankAccountWithLoggerService;
import accounts.services.decorators.BankAccountWithLoggerWithTimeService;
import com.google.inject.Inject;
import interest.InterestSchedulerService;
import notifiers.Notifiers;
import observers.listeners.LargeTransactionListener;
import observers.listeners.NotifierListener;
import observers.listeners.TransactionLogListener;
import interest.InterestService;
import people.services.OwnerService;
import serializers.AccountNumberGsonSerializer;
import serializers.AccountNumberJsonSerializer;
import serializers.AccountNumberXmlSerializer;
import factory.BankAccountFactory;
import people.Owner;
import transfers.TransferService;
import transfers.DepositTransferService;
import transfers.WithdrawTransferService;
import transfers.TransferLoggerService;
import transactions.Transaction;

import java.util.ArrayList;
import java.util.List;

public class App {

    private static final long INTEREST_INTERVAL_MS = 60_000;

    private static final double LARGE_TRANSACTION_LIMIT = 5_000;

    // true = úročení plánuje knihovna Wisp, false = vlastní smyčka while (true)
    private static final boolean USE_WISP_SCHEDULER = true;

    @Inject
    private OwnerService ownerService;

    @Inject
    private BankAccountService bankAccountService;

    @Inject
    private BankAccountWithLoggerService bankAccountWithLoggerService;

    @Inject
    private BankAccountWithLoggerWithTimeService bankAccountWithTimeLoggerService;

    @Inject
    private BankAccountWithLoggerAndTimeLoggerService bankAccountWithLoggerAndTimeLoggerService;

    @Inject
    private BankAccountFactory bankAccountFactory;

    @Inject
    private AccountCreationService accountCreationService;

    @Inject
    private StatementService statementService;

    @Inject
    private TransferLoggerService transferLoggerService;

    @Inject
    private DepositTransferService depositTransferService;

    @Inject
    private WithdrawTransferService withdrawTransferService;

    @Inject
    private TransferService transferService;

    @Inject
    private AccountXmlService accountXmlService;

    @Inject
    private AccountNumberXmlSerializer accountNumberXmlSerializer;

    @Inject
    private AccountNumberJsonSerializer accountNumberJsonSerializer;

    @Inject
    private AccountNumberGsonSerializer accountNumberGsonSerializer;

    @Inject
    private InterestService interestService;

    @Inject
    private InterestSchedulerService interestSchedulerService;

    @Inject
    private Notifiers notifier;

    public void run() {
        // --- Observer: posluchači transakcí ---
        transferService.subscribe(new TransactionLogListener());
        transferService.subscribe(new LargeTransactionListener(LARGE_TRANSACTION_LIMIT));
        transferService.subscribe(new NotifierListener(notifier));

        Owner accountOwner = ownerService.createOwner("Iryna", "Pukas");

        // --- Dekorátory služby pro vytváření účtů ---
        System.out.println("ORIGINAL");
        bankAccountService.createCurrentAccount(accountOwner, 500);
        System.out.println("========");

        System.out.println("WITH LOGGER");
        bankAccountWithLoggerService.createStudentAccount(accountOwner, 500, "Delta");
        System.out.println("========");

        System.out.println("WITH TIME LOGGER");
        BankAccount timeLoggedSavingAccount = bankAccountWithTimeLoggerService.createSavingAccount(accountOwner);
        depositTransferService.deposit(timeLoggedSavingAccount, 10000);
        System.out.println("========");

        System.out.println("WITH LOGGER AND TIME LOGGER");
        bankAccountWithLoggerAndTimeLoggerService.createBusinessAccount(accountOwner, 500);
        System.out.println("========");

        System.out.println("Accounts in service: " + bankAccountService.getBankAccounts().size());


        List<BankAccount> createdAccounts = accountCreationService.createAccounts(
                new AccountRequest("Current Account", () -> bankAccountFactory.createCurrentAccount(accountOwner, 500)),
                new AccountRequest("Student Account", () -> bankAccountFactory.createStudentAccount(accountOwner, 500, "Delta")),
                new AccountRequest("Saving Account", () -> bankAccountFactory.createSavingAccount(accountOwner)),
                new AccountRequest("Business Account", () -> bankAccountFactory.createBusinessAccount(accountOwner, 2000))
        );

        BankAccount bankAccount = createdAccounts.get(0);
        BankAccount studentAccount = createdAccounts.get(1);
        BankAccount savingAccount = createdAccounts.get(2);
        BankAccount businessAccount = createdAccounts.get(3);

        System.out.println("Generated account number: " + bankAccount.getAccountnum());


        List<BankAccount> bankAccounts = new ArrayList<>();
        bankAccounts.add(bankAccount);
        bankAccounts.add(studentAccount);


        for (BankAccount account: bankAccounts){
            if (account instanceof InterestPoint) {
                ((InterestPoint)account).calculateInterest();
            }
        }

        for (BankAccount account: bankAccounts){

            if (account instanceof StudentAccount) {
                StudentAccount stdAccount = (StudentAccount) account;
                System.out.println("school: " + stdAccount.getSchoolName());
            }

            statementService.printBalance(account);

        }


        statementService.printBalance(bankAccount);


        depositTransferService.deposit(bankAccount, 400);
        depositTransferService.deposit(bankAccount, 100);
        depositTransferService.deposit(bankAccount, 200);
        depositTransferService.deposit(bankAccount, 600);

        statementService.printBalance(bankAccount);


        withdrawTransferService.withdraw(bankAccount, 300);
        withdrawTransferService.withdraw(bankAccount, 300);

        withdrawTransferService.withdraw(bankAccount, 100);
        withdrawTransferService.withdraw(bankAccount, 50);
        withdrawTransferService.withdraw(bankAccount, 400);

        statementService.printBalance(bankAccount);

        // --- Simulace převodu mezi dvěma účty ---

        // běžný převod bez poplatku
        transferService.transfer(bankAccount, studentAccount, 100);

        // převod z business účtu – odečte se poplatek 0.3 %
        transferService.transfer(businessAccount, studentAccount, 1000);

        statementService.printBalance(bankAccount);
        statementService.printBalance(studentAccount);
        statementService.printBalance(businessAccount);

        BankAccount euroAccount = bankAccountFactory.createCurrentAccount(accountOwner, 300, Mena.EUR);
        BankAccount dollarAccount = bankAccountFactory.createCurrentAccount(accountOwner, 100, Mena.USD);
        statementService.printBalance(euroAccount);
        statementService.printBalance(dollarAccount);

        transferService.transfer(euroAccount, bankAccount, 10);
        transferService.transfer(bankAccount, dollarAccount, 220);

        statementService.printBalance(euroAccount);
        statementService.printBalance(bankAccount);
        statementService.printBalance(dollarAccount);

        // ošetření vstupů
        try {
            transferService.transfer(bankAccount, bankAccount, 50); // stejný účet
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
        try {
            transferService.transfer(bankAccount, studentAccount, -50); // záporná částka
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
        try {
            transferService.transfer(bankAccount, studentAccount, 1_000_000); // nedostatek prostředků
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }

        // --- Historie transakcí ---
        System.out.println("All transactions:");
        for (Transaction transaction : transferLoggerService.getAll()) {
            statementService.printTransaction(transaction);
        }

        System.out.println("Student account transactions:");
        for (Transaction transaction : transferLoggerService.getByAccount(studentAccount.getAccountnum())) {
            statementService.printTransaction(transaction);
        }

        // --- XML výpis účtů ---

        System.out.println("Account XML:");
        System.out.println(accountXmlService.toXml(bankAccount));

        List<BankAccount> allAccounts = new ArrayList<>();
        allAccounts.add(bankAccount);
        allAccounts.add(studentAccount);
        allAccounts.add(savingAccount);
        allAccounts.add(businessAccount);

        System.out.println("All accounts XML:");
        System.out.println(accountXmlService.toXml(allAccounts));


        System.out.println("Account number XML:");
        System.out.println(accountNumberXmlSerializer.serialize(bankAccount));

        System.out.println("All account numbers XML:");
        System.out.println(accountNumberXmlSerializer.serializeAll(allAccounts));

        // --- JSON výpis čísel účtů ---

        System.out.println("Account number JSON (manual):");
        System.out.println(accountNumberJsonSerializer.serialize(bankAccount));
        System.out.println(accountNumberJsonSerializer.serializeAll(allAccounts));

        System.out.println("Account number JSON (Gson):");
        System.out.println(accountNumberGsonSerializer.serialize(bankAccount));
        System.out.println(accountNumberGsonSerializer.serializeAll(bankAccountService.getBankAccounts()));

        // --- Úročení spořicích účtů jednou za minutu ---
        if (USE_WISP_SCHEDULER) {
            interestSchedulerService.start();
            return;
        }

        while (true) {
            interestService.applyInterest();

            try {
                Thread.sleep(INTEREST_INTERVAL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
