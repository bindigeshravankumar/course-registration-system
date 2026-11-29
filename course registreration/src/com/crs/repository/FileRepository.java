package com.crs.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/** Stores each table as a CSV file inside one folder. No database is used. */
public class FileRepository implements Repository {
    private final Path folder;

    public FileRepository(Path folder) { this.folder = folder; }

    private Path file(String table) { return folder.resolve(table + ".csv"); }

    @Override
    public boolean exists(String table) { return Files.exists(file(table)); }

    @Override
    public List<String> load(String table) throws IOException {
        return Files.readAllLines(file(table), StandardCharsets.UTF_8);
    }

    @Override
    public void save(String table, List<String> lines) throws IOException {
        Files.createDirectories(folder);
        // write a temporary file first, then replace the real one
        Path temp = folder.resolve(table + ".tmp");
        Files.write(temp, lines, StandardCharsets.UTF_8);
        Files.move(temp, file(table), StandardCopyOption.REPLACE_EXISTING);
    }

    @Override
    public void backup(String table) throws IOException {
        // a new name each time, so an older backup is never overwritten
        Path copy = folder.resolve(table + "-" + System.currentTimeMillis() + ".bak");
        Files.copy(file(table), copy, StandardCopyOption.REPLACE_EXISTING);
    }
}
