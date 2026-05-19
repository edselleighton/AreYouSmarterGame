package utils;

import java.io.File;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class AssetPath {
    private AssetPath() {}

    public static String path(String relativePath) {
        return asPath(relativePath).toString();
    }

    public static File file(String relativePath) {
        return asPath(relativePath).toFile();
    }

    public static Path asPath(String relativePath) {
        Path currentDirectoryPath = Paths.get(relativePath);
        if (Files.exists(currentDirectoryPath)) {
            return currentDirectoryPath;
        }

        Path applicationPath = getApplicationDirectory().resolve(relativePath);
        if (Files.exists(applicationPath)) {
            return applicationPath;
        }

        return currentDirectoryPath;
    }

    private static Path getApplicationDirectory() {
        try {
            Path codeLocation = Paths.get(AssetPath.class.getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI());

            if (Files.isRegularFile(codeLocation)) {
                return codeLocation.getParent();
            }

            Path parent = codeLocation.getParent();
            return parent == null ? Paths.get("") : parent;
        } catch (URISyntaxException | SecurityException e) {
            return Paths.get("");
        }
    }
}

