package io.github.raphaelgeiling.hausstudio.core;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

/** Checks the dependency rules between the packages of the core. */
class ArchitectureTest {

    private static final String CORE = "io.github.raphaelgeiling.hausstudio.core";

    private static final JavaClasses CLASSES =
            new ClassFileImporter()
                    .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                    .importPackages(CORE);

    @Test
    void packagesOnlyDependOnLowerLayers() {
        layeredArchitecture()
                .consideringOnlyDependenciesInLayers()
                .withOptionalLayers(true)
                .layer("Element")
                .definedBy(CORE + ".element..")
                .layer("Edit")
                .definedBy(CORE + ".edit..")
                .layer("Shape")
                .definedBy(CORE + ".shape..")
                .layer("File")
                .definedBy(CORE + ".file..")
                .layer("Model")
                .definedBy(CORE + ".model..")
                .layer("Geometry")
                .definedBy(CORE + ".geometry..")
                .whereLayer("Element")
                .mayNotBeAccessedByAnyLayer()
                .whereLayer("Edit")
                .mayOnlyBeAccessedByLayers("Element")
                .whereLayer("Shape")
                .mayOnlyBeAccessedByLayers("Element")
                .whereLayer("File")
                .mayOnlyBeAccessedByLayers("Element")
                .whereLayer("Model")
                .mayOnlyBeAccessedByLayers("Element", "Edit", "Shape", "File")
                .check(CLASSES);
    }

    @Test
    void packagesAreFreeOfCycles() {
        slices().matching(CORE + ".(**)")
                .should()
                .beFreeOfCycles()
                .allowEmptyShould(true)
                .check(CLASSES);
    }

    @Test
    void coreDoesNotUseJavaFx() {
        noClasses()
                .should()
                .dependOnClassesThat()
                .resideInAPackage("javafx..")
                .allowEmptyShould(true)
                .check(CLASSES);
    }

    @Test
    void onlyGeometryUsesJts() {
        noClasses()
                .that()
                .resideOutsideOfPackage(CORE + ".geometry..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("org.locationtech.jts..")
                .allowEmptyShould(true)
                .check(CLASSES);
    }

    @Test
    void onlyFileUsesJackson() {
        noClasses()
                .that()
                .resideOutsideOfPackage(CORE + ".file..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("com.fasterxml.jackson..", "tools.jackson..")
                .allowEmptyShould(true)
                .check(CLASSES);
    }
}
