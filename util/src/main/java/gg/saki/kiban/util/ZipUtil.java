package gg.saki.kiban.util;

import java.util.logging.Logger;
import java.util.logging.Level;
import lombok.experimental.UtilityClass;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * @author ROH0N
 */
@UtilityClass
public class ZipUtil {

    private final Logger LOGGER = Logger.getLogger("Kiban");


    public File zip(String sourcDirPath, String zipPath) throws IOException {

        Path zipFile = Files.createFile(Paths.get(zipPath));
        Path sourceDirPath = Paths.get(sourcDirPath);

        try (ZipOutputStream zipOutputStream = new ZipOutputStream(Files.newOutputStream(zipFile))) {
            try (Stream<Path> paths = Files.walk(sourceDirPath)) {
                paths
                        .filter(path -> !Files.isDirectory(path))
                        .forEach(path -> {
                            ZipEntry zipEntry = new ZipEntry(sourceDirPath.relativize(path).toString());
                            try {
                                zipOutputStream.putNextEntry(zipEntry);
                                Files.copy(path, zipOutputStream);
                                zipOutputStream.closeEntry();
                            } catch (IOException e) {
                                LOGGER.log(Level.SEVERE, "Failed to zip " + path, e);
                            }
                        });
            }
        }

        return zipFile.toFile();
    }

    public void unZip(File file, File destination) throws IOException {

        byte[] buffer = new byte[1024];
        ZipInputStream stream = new ZipInputStream(new FileInputStream(file));

        ZipEntry entry = stream.getNextEntry();

        while (entry != null) {

            File newFile = createFile(destination, entry);

            if (entry.isDirectory()) {

                if (!newFile.isDirectory() && !newFile.mkdirs()) {
                    throw new IOException("Failed to create directory " + newFile + " whilst unzipping " + file.getName());
                }

            } else {

                File parent = newFile.getParentFile();

                if (!parent.isDirectory() && !parent.mkdirs()) {
                    throw new IOException("Failed to create directory " + parent);
                }

                FileOutputStream outputStream = new FileOutputStream(newFile);

                int len;

                while ((len = stream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, len);
                }

                outputStream.close();
            }

            entry = stream.getNextEntry();
        }

        stream.closeEntry();
        stream.close();
    }

    private File createFile(File destination, ZipEntry entry) throws IOException {

        File toReturn = new File(destination, entry.getName());

        String path = destination.getCanonicalPath();
        String destinationPath = toReturn.getCanonicalPath();

        if (!destinationPath.startsWith(path + File.separator)) {
            throw new IOException("Entry is outside of the target dir: " + entry.getName());
        }

        return toReturn;
    }

}
