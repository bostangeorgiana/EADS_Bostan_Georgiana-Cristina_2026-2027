package com.example.vros;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

class DocumentationTests {

    ApplicationModules modules = ApplicationModules.of(VrosApplication.class);

    @Test
    void writeDocumentation() {
        new Documenter(modules, Documenter.Options.defaults().withOutputFolder("docs/modulith"))
                .writeDocumentation();
    }
}