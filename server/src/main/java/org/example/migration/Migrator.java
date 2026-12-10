package org.example.migration;

import com.fasterxml.jackson.databind.node.ObjectNode;

public final class Migrator {

    private static final MigrationStep[] STEPS = {
            new MigrationV1toV2(),
            new MigrationV2toV3()
    };

    private Migrator() {
    }

    public static int versionOf(ObjectNode document) {
        return document.path(FormatVersions.VERSION_FIELD).asInt(FormatVersions.V1);
    }

    public static ObjectNode upgradeToCurrent(ObjectNode document) {
        int version = versionOf(document);
        while (version < FormatVersions.CURRENT) {
            MigrationStep step = stepFrom(version);
            step.upgrade(document);
            version = step.to();
            document.put(FormatVersions.VERSION_FIELD, version);
        }
        return document;
    }

    public static ObjectNode downgradeTo(ObjectNode document, int targetVersion) {
        int version = versionOf(document);
        while (version > targetVersion) {
            MigrationStep step = stepFrom(version - 1);
            step.downgrade(document);
            version = step.from();
            document.put(FormatVersions.VERSION_FIELD, version);
        }
        return document;
    }

    private static MigrationStep stepFrom(int version) {
        for (MigrationStep step : STEPS) {
            if (step.from() == version) {
                return step;
            }
        }
        throw new IllegalStateException("Нет шага миграции с версии " + version);
    }
}
