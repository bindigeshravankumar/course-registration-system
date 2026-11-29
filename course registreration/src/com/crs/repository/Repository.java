package com.crs.repository;

import java.io.IOException;
import java.util.List;

/** Abstraction over storage: the service does not need to know about files. */
public interface Repository {
    /** True if the named table has been saved before. */
    boolean exists(String table);

    List<String> load(String table) throws IOException;

    void save(String table, List<String> lines) throws IOException;

    /** Keeps a copy of a table that contains bad rows. */
    void backup(String table) throws IOException;
}
