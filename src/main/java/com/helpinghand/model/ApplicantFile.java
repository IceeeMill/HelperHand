package com.helpinghand.model;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves applicants waiting for review to a small text file in the user's home folder,
 * so applications are still there the next time the app opens.
 * One applicant per line; each field is URL-encoded and separated by commas.
 */
public final class ApplicantFile {

    private static final Path FILE = Path.of(System.getProperty("user.home"), ".helpinghand", "applicants.txt");

    private ApplicantFile() {}

    public static List<Applicant> load() {
        List<Applicant> list = new ArrayList<>();
        if (!Files.exists(FILE)) return list;
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String[] f = line.split(",", -1);
                if (f.length != 5) continue;
                list.add(new Applicant(dec(f[0]), LocalDate.parse(dec(f[1])), dec(f[2]), dec(f[3]),
                        LocalDateTime.parse(dec(f[4]))));
            }
        } catch (Exception e) {
            System.err.println("Could not read applicants: " + e.getMessage());
        }
        return list;
    }

    public static void save(List<Applicant> applicants) {
        try {
            Files.createDirectories(FILE.getParent());
            List<String> lines = new ArrayList<>();
            for (Applicant a : applicants) {
                lines.add(String.join(",", enc(a.getFullName()), enc(a.getDateOfBirth().toString()),
                        enc(a.getEmail()), enc(a.getPhone()), enc(a.getSubmitted().toString())));
            }
            Files.write(FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Could not save applicants: " + e.getMessage());
        }
    }

    private static String enc(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }
    private static String dec(String s) { return URLDecoder.decode(s, StandardCharsets.UTF_8); }
}
