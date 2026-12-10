package org.example.migration;

public final class FormatVersions {

    public static final int V1 = 1;
    public static final int V2 = 2;
    public static final int V3 = 3;
    public static final String CONTACTS_FIELD = "contacts";

    public static final int MIN = 1;
    public static final int CURRENT = 3;

    public static final String VERSION_FIELD = "schema_version";

    private FormatVersions() {
    }

    public static boolean isSupported(int version) {
        return version >= MIN && version <= CURRENT;
    }

}
