package com.helpinghand;

import com.helpinghand.model.Applicant;
import com.helpinghand.model.ApplicantFile;
import com.helpinghand.model.DataStore;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import javafx.application.Platform;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * A tiny web server inside the app. It serves the volunteer application form at /apply
 * and adds each submission to the Recruiting tab. Anyone on the same network can open the link.
 */
public class RecruitServer {

    private final DataStore data;
    private HttpServer server;
    private int port;

    public RecruitServer(DataStore data) {
        this.data = data;
    }

    /** Starts on port 8080, or the next free port up to 8099. */
    public void start() {
        for (int p = 8080; p < 8100; p++) {
            try {
                server = HttpServer.create(new InetSocketAddress(p), 0);
                port = p;
                break;
            } catch (IOException portInUse) {
                // try the next port
            }
        }
        if (server == null) {
            System.err.println("Recruiting form could not start: no free port between 8080 and 8099.");
            return;
        }
        server.createContext("/apply", this::handle);
        server.start();
    }

    public void stop() {
        if (server != null) server.stop(0);
    }

    public boolean isRunning() { return server != null; }

    /** The link to share, using this computer's address on the local network. */
    public String getLink() {
        return "http://" + localAddress() + ":" + port + "/apply";
    }

    private void handle(HttpExchange ex) throws IOException {
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = parseForm(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            String name = form.getOrDefault("name", "").trim();
            String dob = form.getOrDefault("dob", "").trim();
            String email = form.getOrDefault("email", "").trim();
            String phone = form.getOrDefault("phone", "").trim();

            String error = validate(name, dob, email, phone);
            if (error != null) {
                send(ex, fillForm(error, name, dob, email, phone));
                return;
            }
            Applicant a = new Applicant(name, LocalDate.parse(dob), email, phone, LocalDateTime.now());
            Platform.runLater(() -> {
                data.getApplicants().add(a);
                ApplicantFile.save(data.getApplicants());
            });
            send(ex, page("thanks.html").replace("{{name}}", escape(name.split(" ")[0])));
        } else {
            send(ex, fillForm(null, "", "", "", ""));
        }
    }

    private static String validate(String name, String dob, String email, String phone) {
        if (name.isEmpty() || dob.isEmpty() || email.isEmpty() || phone.isEmpty()) return "Please fill out every field.";
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) return "Please enter a valid email address.";
        if (phone.replaceAll("\\D", "").length() < 10) return "Please enter a 10-digit phone number.";
        try {
            LocalDate d = LocalDate.parse(dob);
            if (d.isAfter(LocalDate.now())) return "Date of birth can't be in the future.";
        } catch (DateTimeParseException e) {
            return "Please enter your date of birth.";
        }
        return null;
    }

    private String fillForm(String error, String name, String dob, String email, String phone) {
        return page("apply.html")
                .replace("{{error}}", error == null ? "" : "<p class=\"error\">" + escape(error) + "</p>")
                .replace("{{name}}", escape(name))
                .replace("{{dob}}", escape(dob))
                .replace("{{email}}", escape(email))
                .replace("{{phone}}", escape(phone))
                .replace("{{today}}", LocalDate.now().toString());
    }

    private static String page(String file) {
        try (InputStream in = RecruitServer.class.getResourceAsStream("web/" + file)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException | NullPointerException e) {
            return "<p>Page not found.</p>";
        }
    }

    private static void send(HttpExchange ex, String html) throws IOException {
        byte[] body = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        ex.sendResponseHeaders(200, body.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(body);
        }
    }

    private static Map<String, String> parseForm(String body) {
        Map<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            int i = pair.indexOf('=');
            if (i < 0) continue;
            map.put(URLDecoder.decode(pair.substring(0, i), StandardCharsets.UTF_8),
                    URLDecoder.decode(pair.substring(i + 1), StandardCharsets.UTF_8));
        }
        return map;
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    /** First IPv4 address on a real network interface, or localhost if none. */
    private static String localAddress() {
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;
                for (InetAddress addr : Collections.list(ni.getInetAddresses())) {
                    if (addr instanceof Inet4Address && addr.isSiteLocalAddress()) return addr.getHostAddress();
                }
            }
        } catch (SocketException ignored) {
            // fall through
        }
        return "localhost";
    }
}
