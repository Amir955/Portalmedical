package com.example.PortalMedical.Services;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDPageContentStream.AppendMode;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.util.Matrix;
import org.springframework.stereotype.Service;

import com.example.PortalMedical.DTO.DocumentPdfRequest;
import com.example.PortalMedical.enteties.PatientEntity;
import com.example.PortalMedical.enteties.UserEntity;

/**
 * Fills the official CNAM forms (downloaded from cnam.nat.tn, "Imprimés") with what the app knows:
 * the original PDF is kept and the values are written into its boxes. The doctor checks, completes,
 * signs and stamps. Positions were measured on the official files (points, origin top-left of the
 * page as displayed) - re-measure them if CNAM publishes a new version of a form.
 *
 * Only the parts meant for the doctor are filled, plus the patient's own identity in "Le malade".
 * The insured person's section (who may be a parent or spouse) and the CNAM doctor's section stay blank.
 */
@Service
public class CnamFormService {

	private static final String APCI_FORM = "/cnam/Formul-APCI.pdf";
	private static final String BULLETIN_FORM = "/cnam/BS1.pdf";

	private static final PDFont FONT = PDType1Font.HELVETICA;
	private static final PDFont BOLD = PDType1Font.HELVETICA_BOLD;
	/** Dark blue, like a pen, so filled values stand out from the printed form. */
	private static final Color INK = new Color(16, 42, 110);

	/** "Demande d'admission en APCI": doctor's certificate, patient identity and the medical report. */
	public byte[] buildDemandeApci(UserEntity doctor, PatientEntity patient, DocumentPdfRequest request) throws IOException {
		try (PDDocument document = load(APCI_FORM)) {
			Date today = new Date();

			// Page 1, left: "A remplir par le médecin traitant"
			try (Writer w = new Writer(document, 0)) {
				w.text(135f, 114f, 11f, BOLD, doctorName(doctor), 260f);
				w.boxes(158.3f, 18.03f, 12, 152f, doctor.getCodeCnam());
				// "après avoir examiné M(me, elle) ....": a name too long for that line goes on the line below
				if (w.fits(patientName(patient), 11f, BOLD, 150f)) {
					w.text(220f, 185f, 11f, BOLD, patientName(patient), 150f);
				} else {
					w.text(52f, 205f, 11f, BOLD, patientName(patient), 310f);
				}
				w.boxes(126.3f, 18.04f, 10, 237.5f, patient.getMatriculeCnam());
				w.date(98.3f, 128.5f, 158.5f, 359f, today);

				// Page 1, right: "Le malade" (the insured person's own section stays blank)
				w.boxes(550.7f, 16.6f, 10, 176.5f, patient.getMatriculeCnam());
				w.text(510f, 396f, 10.5f, FONT, safe(patient.getPrenom()), 280f);
				w.text(500f, 415.5f, 10.5f, FONT, safe(patient.getNom()), 290f);
				w.text(555f, 435f, 10.5f, FONT, formatDate(patient.getAge()), 230f);
			}

			// Page 2, right: "Rapport médical confidentiel"
			try (Writer w = new Writer(document, 1)) {
				String diagnostic = firstNonBlank(request.getApciDiagnostic(), patient.getApciAffection());
				List<String> diagnosticLines = w.wrap(diagnostic, 10.5f, FONT, 270f, 328f, 2);
				if (!diagnosticLines.isEmpty()) {
					w.text(530f, 94.5f, 10.5f, FONT, diagnosticLines.get(0), 270f);
				}
				if (diagnosticLines.size() > 1) {
					w.text(472f, 116.5f, 10.5f, FONT, diagnosticLines.get(1), 328f);
				}
				w.boxes(638.7f, 18.15f, 2, 138.5f, request.getApciCode());

				List<String> observation = w.wrap(request.getApciObservation(), 10f, FONT, 265f, 328f, 14);
				for (int i = 0; i < observation.size(); i++) {
					if (i == 0) {
						w.text(535f, 161.5f, 10f, FONT, observation.get(0), 265f);
					} else {
						w.text(472f, 184.5f + (i - 1) * 19.6f, 10f, FONT, observation.get(i), 328f);
					}
				}
			}
			return save(document);
		}
	}

	/** "Bulletin de remboursement des frais de soins": the health professional's part and the patient. */
	public byte[] buildBulletinSoins(UserEntity doctor, PatientEntity patient, DocumentPdfRequest request) throws IOException {
		try (PDDocument document = load(BULLETIN_FORM)) {
			// Page 1, right: "Le malade" (the insured person's own section stays blank)
			try (Writer w = new Writer(document, 0)) {
				w.boxes(547.3f, 15.8f, 10, 193.5f, patient.getMatriculeCnam());
				w.text(512f, 409.5f, 10.5f, FONT, safe(patient.getPrenom()), 260f);
				w.text(500f, 427.5f, 10.5f, FONT, safe(patient.getNom()), 270f);
				w.text(548f, 446.5f, 10.5f, FONT, formatDate(patient.getAge()), 220f);
				w.text(606f, 462.5f, 10.5f, FONT, safe(patient.getNumtelephone()), 75f);
			}

			// Page 2, left: "A remplir par les professionnels de santé"
			try (Writer w = new Writer(document, 1)) {
				if (request.isBulletinApci()) {
					w.cross(105.7f, 80f, 17.6f, 17.7f);
					w.boxes(105.3f, 19f, 2, 116f, request.getApciCode());
				}
				w.text(180f, 139.5f, 10.5f, BOLD, patientName(patient), 225f);

				// First "Consultations et visites" row
				float row = 186f;
				w.text(61.5f, row, 8f, FONT, new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(new Date()), 44f);
				w.centered(124.2f, row, 9.5f, BOLD, safe(request.getDesignation()), 34f);
				w.centered(170f, row, 9.5f, FONT, safe(request.getHonoraires()), 52f);
				w.centered(236.7f, row, 9.5f, FONT, safe(doctor.getCodeCnam()), 76f);
			}
			return save(document);
		}
	}

	// ------------------------------------------------------------------ helpers

	private PDDocument load(String resource) throws IOException {
		InputStream in = CnamFormService.class.getResourceAsStream(resource);
		if (in == null) {
			throw new IOException("Missing CNAM form " + resource);
		}
		try (InputStream stream = in) {
			return PDDocument.load(stream);
		}
	}

	private byte[] save(PDDocument document) throws IOException {
		if (document.isEncrypted()) {
			// Some official forms carry CNAM's permission settings: keep them as they are on the filled copy.
			AccessPermission permissions = new AccessPermission(document.getCurrentAccessPermission().getPermissionBytes());
			StandardProtectionPolicy policy = new StandardProtectionPolicy(UUID.randomUUID().toString(), "", permissions);
			policy.setEncryptionKeyLength(128);
			document.protect(policy);
		}
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		document.save(out);
		return out.toByteArray();
	}

	private static String doctorName(UserEntity doctor) {
		return join(doctor.getPrenom(), doctor.getNom());
	}

	private static String patientName(PatientEntity patient) {
		return join(patient.getPrenom(), patient.getNom());
	}

	private static String join(String... parts) {
		StringBuilder out = new StringBuilder();
		for (String part : parts) {
			if (part != null && !part.trim().isEmpty()) {
				if (out.length() > 0) {
					out.append(' ');
				}
				out.append(part.trim());
			}
		}
		return out.toString();
	}

	private static String safe(String value) {
		return value == null ? "" : value.trim();
	}

	private static String firstNonBlank(String a, String b) {
		return a != null && !a.trim().isEmpty() ? a.trim() : safe(b);
	}

	private static String formatDate(Date date) {
		return date == null ? "" : new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(date);
	}

	/**
	 * Writes on one page in the coordinates of the page as displayed (x from the left, t from the top),
	 * whatever the page's rotation.
	 */
	private static final class Writer implements AutoCloseable {
		private final PDPageContentStream content;
		private final float displayHeight;

		Writer(PDDocument document, int pageIndex) throws IOException {
			PDPage page = document.getPage(pageIndex);
			float width = page.getMediaBox().getWidth();
			float height = page.getMediaBox().getHeight();
			int rotation = ((page.getRotation() % 360) + 360) % 360;
			content = new PDPageContentStream(document, page, AppendMode.APPEND, true, true);
			if (rotation == 90) {
				// Displayed page: width = height of the media box, turned a quarter clockwise.
				content.transform(new Matrix(0, 1, -1, 0, width, 0));
				displayHeight = width;
			} else {
				displayHeight = height;
			}
		}

		void text(float x, float t, float size, PDFont font, String value, float maxWidth) throws IOException {
			String text = fit(encodable(value, font), font, size, maxWidth);
			if (text.isEmpty()) {
				return;
			}
			content.beginText();
			content.setFont(font, size);
			content.setNonStrokingColor(INK);
			content.newLineAtOffset(x, displayHeight - t);
			content.showText(text);
			content.endText();
		}

		void centered(float centerX, float t, float size, PDFont font, String value, float maxWidth) throws IOException {
			String text = fit(encodable(value, font), font, size, maxWidth);
			text(centerX - width(text, font, size) / 2f, t, size, font, text, maxWidth);
		}

		/** One character per box, from the first box (digits and letters only, e.g. a CNAM code). */
		void boxes(float firstX, float cellWidth, int count, float t, String value) throws IOException {
			if (value == null) {
				return;
			}
			String chars = value.replaceAll("[^0-9A-Za-z]", "");
			for (int i = 0; i < chars.length() && i < count; i++) {
				String c = chars.substring(i, i + 1);
				centered(firstX + cellWidth * i + cellWidth / 2f, t, 11f, BOLD, c, cellWidth);
			}
		}

		/** Fills "__ __ / __ __ / __ __ __ __" whose day, month and year start at the given x. */
		void date(float dayX, float monthX, float yearX, float t, Date date) throws IOException {
			String day = new SimpleDateFormat("dd", Locale.FRANCE).format(date);
			String month = new SimpleDateFormat("MM", Locale.FRANCE).format(date);
			String year = new SimpleDateFormat("yyyy", Locale.FRANCE).format(date);
			spaced(dayX, t, day, 11.5f);
			spaced(monthX, t, month, 11.5f);
			spaced(yearX, t, year, 11.5f);
		}

		private void spaced(float x, float t, String digits, float step) throws IOException {
			for (int i = 0; i < digits.length(); i++) {
				centered(x + step * i + step / 2f - 1.5f, t, 11f, BOLD, digits.substring(i, i + 1), step);
			}
		}

		/** An "X" across a check box. */
		void cross(float x, float t, float w, float h) throws IOException {
			float inset = 4f;
			float top = displayHeight - t;
			content.setStrokingColor(INK);
			content.setLineWidth(1.6f);
			content.moveTo(x + inset, top - inset);
			content.lineTo(x + w - inset, top - h + inset);
			content.moveTo(x + w - inset, top - inset);
			content.lineTo(x + inset, top - h + inset);
			content.stroke();
		}

		/**
		 * Splits text into lines: the first fits firstWidth, the others otherWidth; paragraphs (line
		 * breaks) start a new line. At most maxLines; the last one kept is shortened.
		 */
		List<String> wrap(String value, float size, PDFont font, float firstWidth, float otherWidth, int maxLines)
				throws IOException {
			List<String> lines = new ArrayList<>();
			if (value == null || value.trim().isEmpty()) {
				return lines;
			}
			for (String paragraph : value.trim().split("\\r?\\n")) {
				String clean = encodable(paragraph, font).trim();
				if (clean.isEmpty()) {
					continue;
				}
				StringBuilder line = new StringBuilder();
				for (String word : clean.split("\\s+")) {
					float maxWidth = lines.isEmpty() ? firstWidth : otherWidth;
					String candidate = line.length() == 0 ? word : line + " " + word;
					if (width(candidate, font, size) <= maxWidth || line.length() == 0) {
						line.setLength(0);
						line.append(candidate);
					} else {
						lines.add(line.toString());
						line.setLength(0);
						line.append(word);
					}
				}
				lines.add(line.toString());
			}
			if (lines.size() > maxLines) {
				List<String> kept = new ArrayList<>(lines.subList(0, maxLines));
				float lastWidth = maxLines == 1 ? firstWidth : otherWidth;
				kept.set(maxLines - 1, fit(kept.get(maxLines - 1) + " ...", font, size, lastWidth));
				return kept;
			}
			return lines;
		}

		boolean fits(String value, float size, PDFont font, float maxWidth) throws IOException {
			return width(encodable(value, font), font, size) <= maxWidth;
		}

		private String fit(String text, PDFont font, float size, float maxWidth) throws IOException {
			if (width(text, font, size) <= maxWidth) {
				return text;
			}
			String shortened = text;
			while (shortened.length() > 1 && width(shortened + "...", font, size) > maxWidth) {
				shortened = shortened.substring(0, shortened.length() - 1);
			}
			return shortened.trim() + "...";
		}

		private static float width(String text, PDFont font, float size) throws IOException {
			return font.getStringWidth(text) / 1000f * size;
		}

		/** The standard fonts cover Latin-1 only: other characters become "?". */
		private static String encodable(String value, PDFont font) {
			if (value == null) {
				return "";
			}
			String text = value.replace('’', '\'').replace('‘', '\'').replace('“', '"')
					.replace('”', '"').replace('–', '-').replace('—', '-').replace(' ', ' ');
			StringBuilder out = new StringBuilder();
			for (int i = 0; i < text.length(); i++) {
				char c = text.charAt(i);
				try {
					font.encode(String.valueOf(c));
					out.append(c);
				} catch (IllegalArgumentException | IOException e) {
					out.append('?');
				}
			}
			return out.toString();
		}

		@Override
		public void close() throws IOException {
			content.close();
		}
	}
}
