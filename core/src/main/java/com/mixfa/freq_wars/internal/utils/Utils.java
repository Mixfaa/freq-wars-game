package com.mixfa.freq_wars.internal.utils;

import javax.lang.model.element.ElementKind;
import java.nio.file.Files;
import java.nio.file.Path;

import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

public class Utils {
    private Utils() {
    }

    public static void checkPos(int x, int y) {
        if (x < 0 || x >= GameConstants.WORLD_WIDTH) throw new IllegalStateException("x out of bounds");
        if (y < 0 || y >= GameConstants.WORLD_HEIGHT) throw new IllegalStateException("y out of bounds");
    }

    public static String toMonacoKind(ElementKind kind) {
        return switch (kind) {
            case PACKAGE, MODULE -> "Module";

            case ENUM -> "Enum";
            case CLASS -> "Class";
            case RECORD -> "Class"; // или "Struct", если хочешь визуально отличать

            case ANNOTATION_TYPE, INTERFACE -> "Interface";

            case ENUM_CONSTANT -> "EnumMember";
            case FIELD -> "Field";
            case PARAMETER, BINDING_VARIABLE, RESOURCE_VARIABLE, EXCEPTION_PARAMETER, LOCAL_VARIABLE -> "Variable";

            case METHOD -> "Method";
            case CONSTRUCTOR -> "Constructor";
            case STATIC_INIT, INSTANCE_INIT, OTHER -> "Text";

            case TYPE_PARAMETER -> "TypeParameter";
            case RECORD_COMPONENT -> "Property";

        };
    }

    public static void createCodeStructure() {
        final String GAME_API_JAR = "game-api.jar";
        final String CODE_PATH = "./code";
        final String ASSETS = "./assets";

        final String VSCODE_SETTINGS = """
                {
                    "java.project.referencedLibraries": [
                        "lib/**/*.jar"
                    ],
                    "java.project.sourcePaths": [
                        "src/main/java"
                    ]
                }""";

        try {
            Files.createDirectories(Path.of(CODE_PATH));
            Files.createDirectories(Path.of(CODE_PATH, "lib"));
            Files.createDirectories(Path.of(CODE_PATH, "src/main/java"));
            Files.createDirectories(Path.of(CODE_PATH, ".vscode"));
            var vscodeSettingsFile = Path.of(CODE_PATH, ".vscode/settings.json");
            if (!Files.exists(vscodeSettingsFile))
                Files.createFile(vscodeSettingsFile);

            Files.writeString(vscodeSettingsFile, VSCODE_SETTINGS);
            Files.copy(
                    Path.of(ASSETS, "player-env", GAME_API_JAR),
                    Path.of(CODE_PATH, "lib", GAME_API_JAR),
                    REPLACE_EXISTING
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
