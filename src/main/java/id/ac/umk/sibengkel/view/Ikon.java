package id.ac.umk.sibengkel.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.Icon;

/**
 * Ikon garis 24x24 yang sama dengan ikon di desain Figma (gaya Lucide).
 * Bentuknya ditulis sebagai potongan SVG lalu digambar dengan Java2D, jadi tidak perlu file gambar.
 */
final class Ikon implements Icon {
    private static final Map<String, String> SVG = Map.ofEntries(
            Map.entry("dashboard", "<rect width=\"7\" height=\"9\" x=\"3\" y=\"3\" rx=\"1\"/><rect width=\"7\" height=\"5\" x=\"14\" y=\"3\" rx=\"1\"/>"
                    + "<rect width=\"7\" height=\"9\" x=\"14\" y=\"12\" rx=\"1\"/><rect width=\"7\" height=\"5\" x=\"3\" y=\"16\" rx=\"1\"/>"),
            Map.entry("users", "<path d=\"M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2\"/><circle cx=\"9\" cy=\"7\" r=\"4\"/>"
                    + "<path d=\"M22 21v-2a4 4 0 0 0-3-3.87\"/><path d=\"M16 3.13a4 4 0 0 1 0 7.75\"/>"),
            Map.entry("package", "<path d=\"m7.5 4.27 9 5.15\"/><path d=\"M21 8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16Z\"/>"
                    + "<path d=\"m3.3 7 8.7 5 8.7-5\"/><path d=\"M12 22V12\"/>"),
            Map.entry("clipboard", "<rect width=\"8\" height=\"4\" x=\"8\" y=\"2\" rx=\"1\"/><path d=\"M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2\"/>"
                    + "<path d=\"M12 11h4\"/><path d=\"M12 16h4\"/><path d=\"M8 11h.01\"/><path d=\"M8 16h.01\"/>"),
            Map.entry("file", "<path d=\"M15 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V7Z\"/><path d=\"M14 2v4a2 2 0 0 0 2 2h4\"/>"
                    + "<path d=\"M10 9H8\"/><path d=\"M16 13H8\"/><path d=\"M16 17H8\"/>"),
            Map.entry("wrench", "<path d=\"M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z\"/>"),
            Map.entry("logout", "<path d=\"M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4\"/><path d=\"m16 17 5-5-5-5\"/><path d=\"M21 12H9\"/>"),
            Map.entry("search", "<circle cx=\"11\" cy=\"11\" r=\"8\"/><path d=\"m21 21-4.3-4.3\"/>"),
            Map.entry("calendar", "<path d=\"M8 2v4\"/><path d=\"M16 2v4\"/><rect width=\"18\" height=\"18\" x=\"3\" y=\"4\" rx=\"2\"/><path d=\"M3 10h18\"/>"),
            Map.entry("check", "<path d=\"M20 6 9 17l-5-5\"/>"),
            Map.entry("banknote", "<rect width=\"20\" height=\"12\" x=\"2\" y=\"6\" rx=\"2\"/><circle cx=\"12\" cy=\"12\" r=\"2\"/><path d=\"M6 12h.01M18 12h.01\"/>"),
            Map.entry("alert", "<path d=\"m21.73 18-8-14a2 2 0 0 0-3.48 0l-8 14A2 2 0 0 0 4 21h16a2 2 0 0 0 1.73-3\"/><path d=\"M12 9v4\"/><path d=\"M12 17h.01\"/>"),
            Map.entry("info", "<circle cx=\"12\" cy=\"12\" r=\"10\"/><path d=\"M12 16v-4\"/><path d=\"M12 8h.01\"/>"),
            Map.entry("printer", "<path d=\"M6 18H4a2 2 0 0 1-2-2v-5a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v5a2 2 0 0 1-2 2h-2\"/>"
                    + "<path d=\"M6 9V3a1 1 0 0 1 1-1h10a1 1 0 0 1 1 1v6\"/><rect x=\"6\" y=\"14\" width=\"12\" height=\"8\" rx=\"1\"/>"),
            Map.entry("download", "<path d=\"M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4\"/><path d=\"m7 10 5 5 5-5\"/><path d=\"M12 15V3\"/>"));

    private static final Map<String, List<Shape>> CACHE = new ConcurrentHashMap<>();
    private static final Pattern ELEMEN = Pattern.compile("<(path|circle|rect)\\s([^>]*?)/>");
    private static final Pattern ATRIBUT = Pattern.compile("([a-z]+)=\"([^\"]*)\"");
    private static final Pattern TOKEN = Pattern.compile("[MmLlHhVvCcAaZz]|-?(?:\\d+\\.?\\d*|\\.\\d+)");

    private final List<Shape> bentuk;
    private final int ukuran;
    private final Color warna;

    Ikon(String nama, int ukuran, Color warna) {
        this.bentuk = CACHE.computeIfAbsent(nama, Ikon::urai);
        this.ukuran = ukuran;
        this.warna = warna;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        double skala = ukuran / 24.0;
        g2.scale(skala, skala);
        g2.setColor(warna);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (Shape b : bentuk) {
            g2.draw(b);
        }
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return ukuran;
    }

    @Override
    public int getIconHeight() {
        return ukuran;
    }

    // ---- membaca potongan SVG ----
    private static List<Shape> urai(String nama) {
        String svg = SVG.get(nama);
        if (svg == null) {
            throw new IllegalArgumentException("Ikon tidak dikenal: " + nama);
        }
        List<Shape> hasil = new ArrayList<>();
        Matcher m = ELEMEN.matcher(svg);
        while (m.find()) {
            Map<String, String> a = new HashMap<>();
            Matcher am = ATRIBUT.matcher(m.group(2));
            while (am.find()) {
                a.put(am.group(1), am.group(2));
            }
            switch (m.group(1)) {
                case "circle" -> {
                    double r = angka(a, "r");
                    hasil.add(new Ellipse2D.Double(angka(a, "cx") - r, angka(a, "cy") - r, 2 * r, 2 * r));
                }
                case "rect" -> {
                    double rx = angka(a, "rx");
                    hasil.add(new RoundRectangle2D.Double(angka(a, "x"), angka(a, "y"),
                            angka(a, "width"), angka(a, "height"), 2 * rx, 2 * rx));
                }
                default -> hasil.add(jalur(a.get("d")));
            }
        }
        return List.copyOf(hasil);
    }

    private static double angka(Map<String, String> a, String kunci) {
        String v = a.get(kunci);
        return v == null ? 0 : Double.parseDouble(v);
    }

    /** Perintah path yang dipakai ikon: M, L, H, V, C, A, Z (huruf kecil = relatif). */
    private static Path2D jalur(String d) {
        List<String> tok = new ArrayList<>();
        Matcher m = TOKEN.matcher(d);
        while (m.find()) {
            tok.add(m.group());
        }
        Path2D.Double p = new Path2D.Double();
        double x = 0, y = 0, awalX = 0, awalY = 0;
        char cmd = 'M';
        int i = 0;
        while (i < tok.size()) {
            String t = tok.get(i);
            if (Character.isLetter(t.charAt(0))) {
                cmd = t.charAt(0);
                i++;
                if (cmd == 'Z' || cmd == 'z') {
                    p.closePath();
                    x = awalX;
                    y = awalY;
                }
                continue;
            }
            boolean rel = Character.isLowerCase(cmd);
            double ox = rel ? x : 0, oy = rel ? y : 0;
            switch (Character.toUpperCase(cmd)) {
                case 'M' -> {
                    x = ox + Double.parseDouble(tok.get(i++));
                    y = oy + Double.parseDouble(tok.get(i++));
                    p.moveTo(x, y);
                    awalX = x;
                    awalY = y;
                    cmd = rel ? 'l' : 'L'; // pasangan angka berikutnya berarti garis
                }
                case 'L' -> {
                    x = ox + Double.parseDouble(tok.get(i++));
                    y = oy + Double.parseDouble(tok.get(i++));
                    p.lineTo(x, y);
                }
                case 'H' -> {
                    x = ox + Double.parseDouble(tok.get(i++));
                    p.lineTo(x, y);
                }
                case 'V' -> {
                    y = oy + Double.parseDouble(tok.get(i++));
                    p.lineTo(x, y);
                }
                case 'C' -> {
                    double x1 = ox + Double.parseDouble(tok.get(i++));
                    double y1 = oy + Double.parseDouble(tok.get(i++));
                    double x2 = ox + Double.parseDouble(tok.get(i++));
                    double y2 = oy + Double.parseDouble(tok.get(i++));
                    x = ox + Double.parseDouble(tok.get(i++));
                    y = oy + Double.parseDouble(tok.get(i++));
                    p.curveTo(x1, y1, x2, y2, x, y);
                }
                case 'A' -> {
                    double rx = Double.parseDouble(tok.get(i++));
                    double ry = Double.parseDouble(tok.get(i++));
                    i++; // rotasi sumbu, selalu 0 pada ikon ini
                    boolean besar = Double.parseDouble(tok.get(i++)) != 0;
                    boolean searah = Double.parseDouble(tok.get(i++)) != 0;
                    double nx = ox + Double.parseDouble(tok.get(i++));
                    double ny = oy + Double.parseDouble(tok.get(i++));
                    busur(p, x, y, rx, ry, besar, searah, nx, ny);
                    x = nx;
                    y = ny;
                }
                default -> throw new IllegalArgumentException("Perintah path tidak didukung: " + cmd);
            }
        }
        return p;
    }

    /** Busur elips SVG (rotasi 0) diubah menjadi Arc2D. */
    private static void busur(Path2D p, double x0, double y0, double rx, double ry,
                              boolean besar, boolean searah, double x, double y) {
        if (x0 == x && y0 == y) {
            return;
        }
        rx = Math.abs(rx);
        ry = Math.abs(ry);
        if (rx == 0 || ry == 0) {
            p.lineTo(x, y);
            return;
        }
        double x1 = (x0 - x) / 2, y1 = (y0 - y) / 2;
        double lambda = x1 * x1 / (rx * rx) + y1 * y1 / (ry * ry);
        if (lambda > 1) {
            rx *= Math.sqrt(lambda);
            ry *= Math.sqrt(lambda);
        }
        double pembilang = rx * rx * ry * ry - rx * rx * y1 * y1 - ry * ry * x1 * x1;
        double penyebut = rx * rx * y1 * y1 + ry * ry * x1 * x1;
        double k = Math.sqrt(Math.max(0, pembilang / penyebut)) * (besar == searah ? -1 : 1);
        double cxp = k * rx * y1 / ry, cyp = -k * ry * x1 / rx;
        double cx = cxp + (x0 + x) / 2, cy = cyp + (y0 + y) / 2;
        double ux = (x1 - cxp) / rx, uy = (y1 - cyp) / ry;
        double vx = (-x1 - cxp) / rx, vy = (-y1 - cyp) / ry;
        double sudutAwal = Math.atan2(uy, ux);
        double sudutBusur = Math.atan2(ux * vy - uy * vx, ux * vx + uy * vy);
        if (!searah && sudutBusur > 0) {
            sudutBusur -= 2 * Math.PI;
        } else if (searah && sudutBusur < 0) {
            sudutBusur += 2 * Math.PI;
        }
        // Arc2D memakai sudut berlawanan arah jarum jam dengan sumbu y ke atas
        p.append(new Arc2D.Double(cx - rx, cy - ry, 2 * rx, 2 * ry,
                -Math.toDegrees(sudutAwal), -Math.toDegrees(sudutBusur), Arc2D.OPEN), true);
    }
}
