package com.edupack.seed;

import com.edupack.license.InstituteLicense;
import com.edupack.license.InstituteLicenseRepository;
import com.edupack.license.LicenseIssuance;
import com.edupack.license.LicenseIssuanceRepository;
import com.edupack.license.InstituteLicenseService;
import com.edupack.parameters.bank.context.Bank;
import com.edupack.parameters.bank.context.BankDao;
import com.edupack.parameters.country.context.Country;
import com.edupack.parameters.country.context.CountryCatalog;
import com.edupack.parameters.country.context.CountryDao;
import com.edupack.parameters.currency.context.Models.SystemCurrency;
import com.edupack.parameters.currency.context.Repository.SystemCurrencyRepository;
import com.edupack.parameters.holidays.context.Repositories.HolidayGenerationHistoryRepository;
import com.edupack.parameters.holidays.context.services.HolidayGenerationService;
import com.edupack.parameters.institute.context.CreateInstituteCommand;
import com.edupack.parameters.institute.context.Institute;
import com.edupack.parameters.institute.context.InstituteRepository;
import com.edupack.parameters.institute.enums.SchoolType;
import com.edupack.parameters.paymentMethod.Models.PaymentMethod;
import com.edupack.parameters.paymentMethod.Repositories.PaymentMethodRepository;
import com.edupack.parameters.paymentMethod.services.PaymentMethodService;
import com.edupack.parameters.paymentMethod.services.commands.CreatePaymentMethod;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ParametersLicenseDemoSeeder {

    private final CountryDao countryDao;
    private final SystemCurrencyRepository currencyRepository;
    private final BankDao bankDao;
    private final PaymentMethodRepository paymentMethodRepository;
    private final PaymentMethodService paymentMethodService;
    private final InstituteRepository instituteRepository;
    private final InstituteLicenseRepository instituteLicenseRepository;
    private final InstituteLicenseService instituteLicenseService;
    private final LicenseIssuanceRepository licenseIssuanceRepository;
    private final HolidayGenerationService holidayGenerationService;
    private final HolidayGenerationHistoryRepository holidayHistoryRepository;

    public void seed() {
        Map<String, Long> currencyIds = seedCurrencies();
        seedCountries();
        Map<String, Long> bankIds = seedBanks(currencyIds);
        seedPaymentMethods(currencyIds, bankIds);
        seedInstitutesAndLicenses();
        seedLicenseRegistry();
        seedHolidays();
        log.info("[demo-seed] Parameters & licensing: {} currencies, {} countries, {} banks, {} payment methods, {} institute licenses, {} holiday runs",
                currencyRepository.count(), countryDao.count(), bankDao.count(), paymentMethodRepository.count(),
                instituteLicenseRepository.count(), holidayHistoryRepository.count());
    }

    private Map<String, Long> seedCurrencies() {
        String[][] specs = {
                {"USD", "United States Dollar", "$", "Cent", "1", "true"},
                {"ZAR", "South African Rand", "R", "Cent", "18.5", "false"},
                {"ZMW", "Zambian Kwacha", "ZK", "Ngwee", "26.5", "false"},
                {"BWP", "Botswana Pula", "P", "Thebe", "13.6", "false"},
                {"GBP", "Pound Sterling", "Â£", "Penny", "0.79", "false"},
                {"EUR", "Euro", "â‚¬", "Cent", "0.92", "false"},
                {"KES", "Kenyan Shilling", "KSh", "Cent", "129.0", "false"}
        };
        for (String[] s : specs) {
            if (currencyRepository.findByCode(s[0]).isEmpty()) {
                SystemCurrency c = new SystemCurrency();
                c.setCode(s[0]);
                c.setName(s[1]);
                c.setSymbol(s[2]);
                c.setSubUnitName(s[3]);
                c.setExchangeRate(new BigDecimal(s[4]));
                c.setDefaultCurrency(Boolean.parseBoolean(s[5]));
                c.setDecimalPrecision(2);
                c.setEffectiveDate(LocalDate.now());
                c.setDeleted(false);
                c.setActive(true);
                currencyRepository.save(c);
            }
        }
        Map<String, Long> map = new LinkedHashMap<>();
        currencyRepository.findAll().forEach(c -> map.put(c.getCode(), c.getId()));
        return map;
    }

    private void seedCountries() {
        for (String code : new String[]{"ZW", "ZA", "ZM", "BW", "KE", "GB", "US"}) {
            boolean exists = countryDao.findAll().stream().anyMatch(c -> code.equalsIgnoreCase(c.getCode()) && !c.isDeleted());
            if (exists) {
                continue;
            }
            CountryCatalog.CountryEntry entry = CountryCatalog.find(code);
            Country country = new Country();
            country.setCode(code);
            country.setName(entry == null ? code : entry.name());
            if (entry != null) {
                country.setDialCode(entry.dialCode());
                country.setCurrencyCode(entry.currencyCode());
                country.setCurrencyName(entry.currencyName());
                country.setRegion(entry.region());
            }
            country.setDeleted(false);
            country.setActive(true);
            country.setDefaultCountry("ZW".equalsIgnoreCase(code));
            countryDao.save(country);
        }
        boolean hasDefault = countryDao.findAll().stream()
                .anyMatch(c -> !c.isDeleted() && Boolean.TRUE.equals(c.getDefaultCountry()));
        if (!hasDefault) {
            countryDao.findAll().stream()
                    .filter(c -> !c.isDeleted() && "ZW".equalsIgnoreCase(c.getCode()))
                    .findFirst()
                    .ifPresent(c -> {
                        c.setDefaultCountry(true);
                        countryDao.save(c);
                    });
        }
    }

    private Map<String, Long> seedBanks(Map<String, Long> currencyIds) {
        record BankSpec(String code, String name, String country, String currency, String swift, String address, String branch, String account) {}
        BankSpec[] specs = {
                new BankSpec("CBZ", "CBZ Bank Limited", "ZW", "USD", "COBZZWHX", "60 Kwame Nkrumah Avenue, Harare", "Main Branch", "1000123456789"),
                new BankSpec("STANBIC", "Stanbic Bank Zimbabwe", "ZW", "USD", "SBICZWHX", "Stanbic Centre, 59 Samora Machel Avenue, Harare", "Head Office", "9140001234567"),
                new BankSpec("ECOBANK", "Ecobank Zimbabwe", "ZW", "USD", "ECOCZWHX", "2nd Street, Harare", "Harare CBD", "2010009876543"),
                new BankSpec("FNBZ", "First National Bank Zambia", "ZM", "ZMW", "FIRNZMLX", "Plot 7468, Great East Road, Lusaka", "Lusaka Main", "3000456789012"),
                new BankSpec("ABSA", "Absa Bank South Africa", "ZA", "ZAR", "ABSAZAJJ", "15 Troye Street, Johannesburg", "Johannesburg", "4050123456789"),
                new BankSpec("BARCLAYS", "Barclays Bank UK", "GB", "GBP", "BARCGB22", "1 Churchill Place, London", "London HQ", "2000198765432")
        };
        for (BankSpec s : specs) {
            if (bankDao.findByCode(s.code()).isPresent()) {
                continue;
            }
            Bank bank = new Bank();
            bank.setCode(s.code());
            bank.setName(s.name());
            bank.setCountryCode(s.country());
            bank.setCurrencyId(currencyIds.get(s.currency()));
            bank.setSwiftCode(s.swift());
            bank.setHeadOfficeAddress(s.address());
            bank.setBranch(s.branch());
            bank.setAccountNumber(s.account());
            bank.setContactDetails("+263 242 700 000");
            bank.setDeleted(false);
            bank.setActive(true);
            bankDao.save(bank);
        }
        Map<String, Long> map = new LinkedHashMap<>();
        bankDao.findAll().forEach(b -> map.put(b.getCode(), b.getId()));
        return map;
    }

    private void seedPaymentMethods(Map<String, Long> currencyIds, Map<String, Long> bankIds) {
        if (paymentMethodRepository.count() > 0) {
            return;
        }
        record PmSpec(String name, String desc, String currency, String type, String country, String bank, boolean needsRef, String ledger) {}
        PmSpec[] specs = {
                new PmSpec("EcoCash", "Mobile money wallet payments", "USD", "MOBILE_MONEY", "ZW", null, true, "REC-ECOCASH"),
                new PmSpec("CBZ Bank Transfer", "Direct bank transfer to CBZ Bank", "USD", "BANK_TRANSFER", "ZW", "CBZ", true, "BANK-CBZ"),
                new PmSpec("Stanbic Visa/Mastercard", "Card payment via Stanbic merchant", "USD", "CARD", "ZW", "STANBIC", true, "CARD-STANBIC"),
                new PmSpec("Cash", "Cash payments at finance office", "USD", "CASH", "ZW", null, false, "CASH"),
                new PmSpec("PayNow", "Online ZIPIT/ PayNow payment", "USD", "ONLINE", "ZW", "ECOBANK", true, "ONLINE-PAYNOW"),
                new PmSpec("Zambia Mobile Money", "Mobile money payments in Zambia", "ZMW", "MOBILE_MONEY", "ZM", "FNBZ", true, "MOBILE-ZM"),
                new PmSpec("EFT South Africa", "Electronic funds transfer", "ZAR", "BANK_TRANSFER", "ZA", "ABSA", true, "EFT-ZA"),
                new PmSpec("UK Bank Transfer", "Faster payments bank transfer", "GBP", "BANK_TRANSFER", "GB", "BARCLAYS", true, "BACS-GB")
        };
        for (PmSpec s : specs) {
            CreatePaymentMethod cmd = new CreatePaymentMethod();
            cmd.setName(s.name());
            cmd.setDescription(s.desc());
            cmd.setCurrency(currencyIds.get(s.currency()));
            cmd.setType(s.type());
            cmd.setCountryCode(s.country());
            cmd.setBankId(s.bank() == null ? null : bankIds.get(s.bank()));
            cmd.setRequiresReference(s.needsRef());
            cmd.setRequiresUpload(false);
            cmd.setLedgerCode(s.ledger());
            cmd.setTransactionFeeType("NONE");
            cmd.setTransactionFeeValue(BigDecimal.ZERO);
            try {
                paymentMethodService.create(cmd);
            } catch (RuntimeException ex) {
                log.warn("[demo-seed] Could not seed payment method {}: {}", s.name(), ex.getMessage());
            }
        }
    }

    private void seedInstitutesAndLicenses() {
        Map<String, Long> instituteIds = new LinkedHashMap<>();
        for (Institute institute : instituteRepository.findAll()) {
            if (!institute.isDeleted()) {
                instituteIds.putIfAbsent(institute.getEmail(), institute.getId());
            }
        }
        if (instituteIds.isEmpty()) {
            instituteIds.put("registry@edupack.local", createInstitute("Edupack University", "registry@edupack.local", "+263242303030", "Knowledge for Service", "To be a leading technology-enabled university in Africa."));
            instituteIds.put("zambia@edupack.local", createInstitute("Edupack Zambia Campus", "zambia@edupack.local", "+260211250000", "Learning without Borders", "To expand inclusive higher education across Southern Africa."));
        }
        if (instituteLicenseRepository.count() > 0) {
            return;
        }
        Long mainId = instituteIds.getOrDefault("registry@edupack.local", instituteIds.values().iterator().next());
        Long campusId = instituteIds.size() > 1 ? instituteIds.get("zambia@edupack.local") : mainId;
        createLicense(mainId, "ZW-HQ", "Edupack University", "ZW", "EDUPACK-ZW-2026-0001", "ENTERPRISE", 500, 10, 365);
        createLicense(campusId, "ZM-CAMPUS", "Edupack Zambia Campus", "ZM", "EDUPACK-ZM-2026-0002", "STANDARD", 150, 3, 270);
    }

    private Long createInstitute(String name, String email, String phone, String moto, String vision) {
        CreateInstituteCommand cmd = new CreateInstituteCommand();
        cmd.setName(name);
        cmd.setEmail(email);
        cmd.setTelephone(phone);
        cmd.setMoto(moto);
        cmd.setVision(vision);
        cmd.setType(SchoolType.TERTIARY_LEVEL);
        Institute institute = Institute.fromCommand(cmd);
        institute.setDeleted(false);
        institute.setActive(true);
        institute = instituteRepository.save(institute);
        return institute.getId();
    }

    private void createLicense(Long instituteId, String code, String name, String country, String key, String type,
                               int maxUsers, int maxCampuses, int durationDays) {
        InstituteLicense license = new InstituteLicense();
        license.setInstituteId(instituteId);
        license.setInstituteCode(code);
        license.setInstituteName(name);
        license.setCountryCode(country);
        license.setLicenseKey(key);
        license.setLicenseType(type);
        license.setIssuedTo(name);
        license.setIssuedDate(LocalDate.now());
        license.setExpiresDate(LocalDate.now().plusDays(durationDays));
        license.setGraceDays(14);
        license.setMaxUsers(maxUsers);
        license.setMaxCampuses(maxCampuses);
        license.setOfflineGraceHours(72);
        license.setNotes("Seeded institute subscription for online verification demo");
        instituteLicenseService.create(license);
    }

    private void seedLicenseRegistry() {
        if (licenseIssuanceRepository.count() > 0) {
            return;
        }
        for (InstituteLicense license : instituteLicenseRepository.findByDeletedFalseOrderByIdDesc()) {
            LicenseIssuance issuance = new LicenseIssuance();
            issuance.setLicenseKey(license.getLicenseKey());
            issuance.setLicenseType(license.getLicenseType());
            issuance.setIssuedTo(license.getIssuedTo());
            issuance.setInstituteCode(license.getInstituteCode());
            issuance.setCountryCode(license.getCountryCode());
            issuance.setIssuedDate(license.getIssuedDate());
            issuance.setExpiresDate(license.getExpiresDate());
            issuance.setGraceDays(license.getGraceDays());
            issuance.setMaxUsers(license.getMaxUsers());
            issuance.setMaxCampuses(license.getMaxCampuses());
            issuance.setStatus("ACTIVE");
            issuance.setSignature("EDUPACK::" + license.getLicenseKey() + "::" + license.getExpiresDate());
            issuance.setNotes("Seeded central license registry entry");
            issuance.setDeleted(false);
            issuance.setActive(true);
            licenseIssuanceRepository.save(issuance);
        }
    }

    private void seedHolidays() {
        if (holidayHistoryRepository.count() > 0) {
            return;
        }
        int year = LocalDate.now().getYear();
        for (String code : new String[]{"ZW", "ZA", "ZM", "BW", "KE", "GB", "US"}) {
            holidayGenerationService.generateAndRecord(year, code, "SEED", "system");
        }
        holidayGenerationService.generateAndRecord(year - 1, "ZW", "SEED", "system");
        holidayGenerationService.generateAndRecord(year + 1, "ZW", "SEED", "system");
    }
}

