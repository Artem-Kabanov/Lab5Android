package org.gradle.wrapper;

import java.io.*;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * Small offline-generated bootstrapper packaged because the build environment
 * cannot fetch Gradle's official wrapper JAR. On the developer's machine it
 * downloads the official distribution URL from gradle-wrapper.properties.
 */
public final class GradleWrapperMain {
    public static void main(String[] args) throws Exception {
        File root = new File(System.getProperty("user.dir"));
        File propertiesFile = new File(root, "gradle/wrapper/gradle-wrapper.properties");
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(propertiesFile)) { props.load(in); }
        String url = props.getProperty("distributionUrl");
        if (url == null || !url.startsWith("https://services.gradle.org/distributions/gradle-")) {
            throw new IllegalArgumentException("Unexpected Gradle distribution URL: " + url);
        }
        String filename = url.substring(url.lastIndexOf('/') + 1);
        String versionDir = filename.replace("-bin.zip", "").replace("-all.zip", "");
        Path cache = Paths.get(System.getProperty("user.home"), ".gradle", "wrapper", "dists", "local-bootstrap");
        Path gradleDir = cache.resolve(versionDir);
        Path executable = gradleDir.resolve("bin").resolve(isWindows() ? "gradle.bat" : "gradle");
        if (!Files.isRegularFile(executable)) {
            Files.createDirectories(cache);
            Path archive = cache.resolve(filename);
            System.out.println("Downloading official Gradle distribution: " + url);
            if (!Files.isRegularFile(archive)) {
                Path temporary = cache.resolve(filename + ".part");
                try (InputStream in = URI.create(url).toURL().openStream()) {
                    Files.copy(in, temporary, StandardCopyOption.REPLACE_EXISTING);
                }
                Files.move(temporary, archive, StandardCopyOption.REPLACE_EXISTING);
            }
            try (ZipInputStream in = new ZipInputStream(Files.newInputStream(archive))) {
                ZipEntry e;
                while ((e = in.getNextEntry()) != null) {
                    Path target = cache.resolve(e.getName()).normalize();
                    if (!target.startsWith(cache)) throw new IOException("Unsafe ZIP entry");
                    if (e.isDirectory()) Files.createDirectories(target);
                    else {
                        Files.createDirectories(target.getParent());
                        Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                    }
                    in.closeEntry();
                }
            }
            executable.toFile().setExecutable(true);
        }
        ArrayList<String> command = new ArrayList<>();
        command.add(executable.toAbsolutePath().toString());
        command.addAll(Arrays.asList(args));
        ProcessBuilder builder = new ProcessBuilder(command)
            .directory(root).inheritIO();
        int status = builder.start().waitFor();
        System.exit(status);
    }
    private static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win");
    }
}
