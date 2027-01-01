package io.github.raphaelgeiling.hausstudio.desktop;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideOutsideOfPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

/** Checks the dependency rules between the packages of the desktop application. */
class ArchitectureTest {

    private static final String DESKTOP = "io.github.raphaelgeiling.hausstudio.desktop";
    private static final String CONTROL = DESKTOP + ".control..";
    private static final String VIEW_2D = DESKTOP + ".view2d..";
    private static final String VIEW_3D = DESKTOP + ".view3d..";
    private static final String WINDOW = DESKTOP + ".window..";

    private static final JavaClasses CLASSES =
            new ClassFileImporter()
                    .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                    .importPackages(DESKTOP);

    @Test
    void controlsDoNotUseOtherPackages() {
        noClasses()
                .that()
                .resideInAPackage(CONTROL)
                .should()
                .dependOnClassesThat(
                        resideInAPackage(DESKTOP + "..").and(resideOutsideOfPackage(CONTROL)))
                .check(CLASSES);
    }

    @Test
    void viewsDoNotUseEachOtherOrTheWindow() {
        noClasses()
                .that()
                .resideInAPackage(VIEW_2D)
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(VIEW_3D, WINDOW)
                .check(CLASSES);
        noClasses()
                .that()
                .resideInAPackage(VIEW_3D)
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(VIEW_2D, WINDOW)
                .check(CLASSES);
    }

    @Test
    void packagesAreFreeOfCycles() {
        slices().matching(DESKTOP + ".(**)").should().beFreeOfCycles().check(CLASSES);
    }
}
