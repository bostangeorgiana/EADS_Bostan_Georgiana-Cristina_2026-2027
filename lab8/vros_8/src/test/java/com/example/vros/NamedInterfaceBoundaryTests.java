package com.example.vros;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NamedInterfaceBoundaryTests {

    @Test
    void detectsIntentionalBoundaryViolation() {
        ApplicationModules modulesWithTestCode = ApplicationModules.of("com.example.vros", location -> true);

        assertThatThrownBy(modulesWithTestCode::verify)
                .hasMessageContaining("BoundaryViolationExample")
                .hasMessageContaining("DriverApi");
    }
}