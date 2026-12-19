package io.github.guifami.haktoo;

import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;
import org.junit.jupiter.api.Test;

class ArchitectureTest {

    private static final String ROOT = "io.github.guifami.haktoo";

    private final com.tngtech.archunit.core.domain.JavaClasses classes =
            new ClassFileImporter().withImportOption(new DoNotIncludeTests()).importPackages(ROOT);

    @Test
    void dependenciesPointToTheDomain() {
        layeredArchitecture().consideringOnlyDependenciesInLayers()
                .layer("main").definedBy(ROOT)
                .layer("ui").definedBy(ROOT + ".ui")
                .layer("infrastructure").definedBy(ROOT + ".infrastructure")
                .layer("application").definedBy(ROOT + ".application..")
                .layer("domain").definedBy(ROOT + ".domain")
                .whereLayer("main").mayNotBeAccessedByAnyLayer()
                .whereLayer("ui").mayOnlyBeAccessedByLayers("main")
                .whereLayer("infrastructure").mayOnlyBeAccessedByLayers("main")
                .whereLayer("application").mayOnlyBeAccessedByLayers("main", "ui", "infrastructure")
                .check(classes);
    }

    @Test
    void rulesOfTheQuizOnlyNeedTheLanguage() {
        ArchRuleDefinition.classes().that().resideInAnyPackage(ROOT + ".domain", ROOT + ".application..")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage("java.lang..", "java.time", "java.util..", ROOT + ".domain", ROOT + ".application..")
                .check(classes);
    }
}
