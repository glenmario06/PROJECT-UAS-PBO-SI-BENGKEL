package id.ac.umk.sibengkel.util;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import id.ac.umk.sibengkel.model.Laporan;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/** Mengekspor Laporan apa pun (nota maupun rekap) ke PDF memakai OpenPDF. */
public final class LaporanPdf {
    private static final Font BIASA = FontFactory.getFont(FontFactory.HELVETICA, 10);
    private static final Font TEBAL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
    private static final Font JUDUL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15);

    private LaporanPdf() {
    }

    public static void ekspor(Laporan laporan, File tujuan) throws IOException {
        try (FileOutputStream out = new FileOutputStream(tujuan)) {
            Document dokumen = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(dokumen, out);
            dokumen.open();
            dokumen.add(new Paragraph("SIBengkel - Bengkel Servis Motor", BIASA));
            Paragraph judul = new Paragraph(laporan.judul(), JUDUL);
            judul.setSpacingAfter(8);
            dokumen.add(judul);
            for (String baris : laporan.keterangan()) {
                dokumen.add(new Paragraph(baris, BIASA));
            }
            dokumen.add(tabelIsi(laporan));
            dokumen.add(tabelRingkasan(laporan));
            dokumen.add(new Paragraph(laporan.catatan(), BIASA));
            dokumen.close();
        } catch (DocumentException e) {
            throw new IOException("Gagal menyusun PDF.", e);
        }
    }

    private static PdfPTable tabelIsi(Laporan laporan) throws DocumentException {
        PdfPTable tabel = new PdfPTable(laporan.kolom().length);
        tabel.setWidthPercentage(100);
        tabel.setSpacingBefore(12);
        tabel.setHeaderRows(1); // judul kolom diulang di tiap halaman
        float[] lebar = new float[laporan.kolom().length];
        for (int i = 0; i < lebar.length; i++) {
            lebar[i] = i == 1 ? 2.2f : (i == 3 || (i == 4 && lebar.length > 6) ? 0.8f : 1.25f);
        }
        tabel.setWidths(lebar);
        for (int i = 0; i < laporan.kolom().length; i++) {
            PdfPCell sel = sel(laporan.kolom()[i], TEBAL, i >= laporan.kolomAngka());
            sel.setBackgroundColor(new Color(0xDC, 0xE6, 0xF1));
            tabel.addCell(sel);
        }
        for (String[] baris : laporan.baris()) {
            for (int i = 0; i < baris.length; i++) {
                tabel.addCell(sel(baris[i], BIASA, i >= laporan.kolomAngka()));
            }
        }
        return tabel;
    }

    private static PdfPTable tabelRingkasan(Laporan laporan) {
        PdfPTable tabel = new PdfPTable(2);
        tabel.setWidthPercentage(45);
        tabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
        tabel.setSpacingBefore(8);
        tabel.setSpacingAfter(12);
        for (String[] baris : laporan.ringkasan()) {
            tabel.addCell(sel(baris[0], TEBAL, false));
            tabel.addCell(sel(baris[1], TEBAL, true));
        }
        return tabel;
    }

    private static PdfPCell sel(String teks, Font font, boolean kanan) {
        PdfPCell sel = new PdfPCell(new Phrase(teks, font));
        sel.setPadding(5);
        sel.setHorizontalAlignment(kanan ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT);
        return sel;
    }
}
