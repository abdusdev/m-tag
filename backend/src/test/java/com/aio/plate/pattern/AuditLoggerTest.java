package com.aio.plate.pattern;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Modifier;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@ExtendWith(OutputCaptureExtension.class)
class AuditLoggerTest {

    @Test
    void hasExactlyOneInstance() {
        assertThat(AuditLogger.getInstance()).isSameAs(AuditLogger.getInstance());
        assertThat(Arrays.stream(AuditLogger.class.getDeclaredConstructors()))
                .allMatch(constructor -> Modifier.isPrivate(constructor.getModifiers()));
    }

    @Test
    void writesOneLinePerAction(CapturedOutput output) {
        AuditLogger.getInstance().record("someone", "did a thing\nfake entry");

        assertThat(output).contains("actor=someone action=did a thing fake entry");
    }
}
