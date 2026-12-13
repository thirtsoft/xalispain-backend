package com.xalispain.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

public class ArchitectureTest {

    private static final JavaClasses CLASSES =
            new ClassFileImporter().importPackages("com.xalispain");

    @Test
    void domainShouldNotDependOnWeb() {
        ArchRule rule = noClasses()
                .that()
                .resideInAnyPackage("com.xalispain..domain..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("com.xalispain..web..");

        rule.check(CLASSES);
    }

    @Test
    void domainShouldNotDependOnInfrastructure() {
        ArchRule rule = noClasses()
                .that()
                .resideInAnyPackage("com.xalispain..domain..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("com.xalispain..infrastructure..");

        rule.check(CLASSES);
    }

    @Test
    void applicationShouldNotDependOnWeb() {
        ArchRule rule = noClasses()
                .that()
                .resideInAnyPackage("com.xalispain..application..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("com.xalispain..web..");

        rule.check(CLASSES);
    }
}
