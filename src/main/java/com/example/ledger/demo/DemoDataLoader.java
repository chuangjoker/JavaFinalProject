package com.example.ledger.demo;

import com.example.ledger.balance.BalanceService;
import com.example.ledger.expense.SharedExpenseService;
import com.example.ledger.expense.SplitForm;
import com.example.ledger.expense.SplitType;
import com.example.ledger.group.ExpenseGroup;
import com.example.ledger.group.GroupService;
import com.example.ledger.personal.Category;
import com.example.ledger.personal.CategoryService;
import com.example.ledger.personal.EntryForm;
import com.example.ledger.personal.EntryType;
import com.example.ledger.personal.PersonalEntryService;
import com.example.ledger.recurring.RecurringExpenseService;
import com.example.ledger.recurring.RecurringForm;
import com.example.ledger.user.RegistrationForm;
import com.example.ledger.user.User;
import com.example.ledger.user.UserRepository;
import com.example.ledger.user.UserService;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.util.StringUtils;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Fills an empty demo database with a realistic story, going through the same services the pages use.
 * Only active with the "demo" (English) or "demo-zh" (Chinese) profile, because it creates accounts with a published password.
 * The story is told in the language of {@code ledger.language}.
 */
@Component
@Profile({"demo", "demo-zh"})
public class DemoDataLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataLoader.class);
    private static final String PASSWORD = "demo12345";

    private final UserService userService;
    private final UserRepository users;
    private final CategoryService categories;
    private final PersonalEntryService entries;
    private final GroupService groups;
    private final SharedExpenseService expenses;
    private final BalanceService balances;
    private final RecurringExpenseService recurring;
    private final Clock clock;
    private final MessageSource text;
    private final Locale language;

    public DemoDataLoader(UserService userService, UserRepository users, CategoryService categories,
                          PersonalEntryService entries, GroupService groups, SharedExpenseService expenses,
                          BalanceService balances, RecurringExpenseService recurring, Clock clock,
                          @Value("${ledger.language:zh-TW}") String language) {
        this.userService = userService;
        this.users = users;
        this.categories = categories;
        this.entries = entries;
        this.groups = groups;
        this.expenses = expenses;
        this.balances = balances;
        this.recurring = recurring;
        this.clock = clock;
        this.language = StringUtils.parseLocale(language);
        ResourceBundleMessageSource bundle = new ResourceBundleMessageSource();
        bundle.setBasename("demo-data");
        bundle.setDefaultEncoding("UTF-8");
        bundle.setFallbackToSystemLocale(false);
        this.text = bundle;
    }

    private String t(String key) {
        return text.getMessage(key, null, language);
    }

    @Override
    public void run(ApplicationArguments args) {
        if (users.findByEmail("alice@demo.com").isPresent()) {
            log.info("Demo data is already there, leaving it alone.");
            return;
        }
        LocalDate monthStart = LocalDate.now(clock).withDayOfMonth(1);

        User alice = register("alice@demo.com", "Alice");
        User bob = register("bob@demo.com", "Bob");
        User carol = register("carol@demo.com", "Carol");

        addAlicesPersonalEntries(alice, monthStart);
        addTravelGroup(alice, bob, carol, monthStart);
        addHousehold(alice, bob, monthStart);

        log.info("Demo data loaded. Log in as alice@demo.com, bob@demo.com or carol@demo.com (password {})",
                PASSWORD);
    }

    private User register(String email, String displayName) {
        RegistrationForm form = new RegistrationForm();
        form.setEmail(email);
        form.setPassword(PASSWORD);
        form.setDisplayName(displayName);
        return userService.register(form);
    }

    private void addAlicesPersonalEntries(User alice, LocalDate monthStart) {
        Category salary = categories.create(alice, t("category.salary"));
        Category food = categories.create(alice, t("category.food"));
        Category transport = categories.create(alice, t("category.transport"));
        Category fun = categories.create(alice, t("category.fun"));
        LocalDate lastMonth = monthStart.minusMonths(1);

        entry(alice, monthStart, EntryType.INCOME, 50000, salary, t("note.salary"));
        entry(alice, monthStart, EntryType.EXPENSE, 120, food, t("note.lunch"));
        entry(alice, monthStart, EntryType.EXPENSE, 85, food, t("note.breakfast"));
        entry(alice, monthStart, EntryType.EXPENSE, 70, transport, t("note.metro"));
        entry(alice, monthStart, EntryType.EXPENSE, 500, fun, t("note.movie"));
        entry(alice, lastMonth, EntryType.INCOME, 50000, salary, t("note.salary"));
        entry(alice, lastMonth, EntryType.EXPENSE, 260, food, t("note.dinnerOut"));
        entry(alice, lastMonth, EntryType.EXPENSE, 140, transport, t("note.taxi"));
    }

    private void entry(User owner, LocalDate date, EntryType type, long amount, Category category, String note) {
        EntryForm form = new EntryForm();
        form.setDate(date);
        form.setType(type);
        form.setAmount(amount);
        form.setCategoryId(category.getId());
        form.setNote(note);
        entries.create(owner, form);
    }

    /** One group with all three split types, a leftover unit and a partial repayment. */
    private void addTravelGroup(User alice, User bob, User carol, LocalDate date) {
        ExpenseGroup group = groups.create(alice, t("group.travel"), false);
        groups.join(bob, group.getInviteCode());
        groups.join(carol, group.getInviteCode());
        Long id = group.getId();
        List<Long> everyone = List.of(alice.getId(), bob.getId(), carol.getId());

        expenses.create(alice, id, split(t("expense.lodging"), date, 6000, alice, SplitType.EQUAL, everyone, Map.of()));
        expenses.create(bob, id, split(t("expense.dinner"), date, 1800, bob, SplitType.EXACT, everyone, Map.of(
                alice.getId(), BigDecimal.valueOf(800),
                bob.getId(), BigDecimal.valueOf(600),
                carol.getId(), BigDecimal.valueOf(400))));
        expenses.create(carol, id, split(t("expense.carRental"), date, 3000, carol, SplitType.PERCENTAGE, everyone, Map.of(
                alice.getId(), BigDecimal.valueOf(50),
                bob.getId(), BigDecimal.valueOf(30),
                carol.getId(), BigDecimal.valueOf(20))));
        // 100 does not divide by 3, so someone pays the leftover unit (34 / 33 / 33).
        expenses.create(alice, id, split(t("expense.streetFood"), date, 100, alice, SplitType.EQUAL, everyone, Map.of()));

        balances.settle(bob, id, alice.getId(), "500");
    }

    /** A household group whose monthly rent and internet bill were already due when the demo was set up. */
    private void addHousehold(User alice, User bob, LocalDate monthStart) {
        ExpenseGroup home = groups.create(alice, t("group.home"), true);
        groups.join(bob, home.getInviteCode());
        List<Long> both = List.of(alice.getId(), bob.getId());

        recurring.create(alice, home.getId(),
                template(t("recurring.rent"), monthStart.minusMonths(3), 5, 15000, alice, both));
        recurring.create(bob, home.getId(),
                template(t("recurring.internet"), monthStart.minusMonths(2), 15, 800, bob, both));
    }

    private static SplitForm split(String description, LocalDate date, long amount, User payer, SplitType type,
                                   List<Long> participants, Map<Long, BigDecimal> values) {
        SplitForm form = new SplitForm();
        form.setDescription(description);
        form.setDate(date);
        form.setAmount(amount);
        form.setPayerId(payer.getId());
        form.setSplitType(type);
        form.getParticipantIds().addAll(participants);
        form.getValues().putAll(values);
        return form;
    }

    private static RecurringForm template(String description, LocalDate start, int day, long amount, User payer,
                                          List<Long> participants) {
        RecurringForm form = new RecurringForm();
        form.setDescription(description);
        form.setDate(start);
        form.setDayOfMonth(day);
        form.setAmount(amount);
        form.setPayerId(payer.getId());
        form.setSplitType(SplitType.EQUAL);
        form.getParticipantIds().addAll(participants);
        return form;
    }
}
