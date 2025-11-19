package com.example.benchmark;

import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import org.apache.commons.validator.EmailValidator;
import org.apache.commons.validator.GenericValidator;
import org.openjdk.jmh.annotations.*;

import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 3)
@Measurement(iterations = 5)
@Fork(1)
@State(Scope.Benchmark)
public class EmailValidationBenchMark {
    private static final Pattern JAVA_EMAIL_PATTERN = Pattern.compile(
            "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$",
            Pattern.CASE_INSENSITIVE
    );

    private static final EmailValidator COMMONS_EMAIL_VALIDATOR = EmailValidator.getInstance();

    @Param({"test@example.com", "invalid@@domain..com", "user.name+label@sub.domain.org"})
    private String email;

    // --- 1. Old GenericValidator ---
    @Benchmark
    public boolean testGenericValidator() {
        return GenericValidator.isEmail(email);
    }

    // --- 2. New Commons EmailValidator ---
    @Benchmark
    public boolean testCommonsEmailValidator() {
        return COMMONS_EMAIL_VALIDATOR.isValid(email);
    }

    // --- 3. Java Regex ---
    @Benchmark
    public boolean testJavaRegexValidator() {
        return email != null && JAVA_EMAIL_PATTERN.matcher(email).matches();
    }

    // --- 4. Jakarta Mail ---
    @Benchmark
    public boolean testJakartaMailValidator() {
        try {
            InternetAddress addr = new InternetAddress(email);
            addr.validate();
            return true;
        } catch (AddressException e) {
            return false;
        }
    }
}
