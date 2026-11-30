package com.example.PortalMedical.Services;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.Collections;
import java.util.Date;

import javax.imageio.ImageIO;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

import com.example.PortalMedical.DTO.OrdonnancePdfLine;
import com.example.PortalMedical.DTO.OrdonnancePdfRequest;
import com.example.PortalMedical.enteties.PatientEntity;
import com.example.PortalMedical.enteties.Specialite;
import com.example.PortalMedical.enteties.UserEntity;

/** The letterhead prints the practice address, titles and registration codes when they are filled in. */
class MedicalPdfLetterheadTest {

	@Test
	void letterheadShowsAddressTitlesAndCodes() throws Exception {
		UserEntity doctor = new UserEntity();
		doctor.setPrenom("Amir");
		doctor.setNom("Gafsi");
		doctor.setSpecialite(Specialite.CARDIOLOGUE);
		doctor.setTitres("Ancien interne des hôpitaux de Tunis\nDiplômé de la Faculté de Médecine de Monastir");
		doctor.setAdresseCabinet("Avenue Habib Bourguiba, Immeuble Essalem, 1er étage");
		doctor.setCodepostal(5080);
		doctor.setVille("Teboulba");
		doctor.setNumtelephone("73 000 000");
		doctor.setEmail("cabinet@example.test");
		doctor.setCodeCnam("12/34567");
		doctor.setNumeroOrdre("98765");

		PatientEntity patient = new PatientEntity();
		patient.setPrenom("Mohamed Amine");
		patient.setNom("Ben Abdallah El Hammami");
		patient.setCin("06979776");
		patient.setNumtelephone("25252525");
		patient.setAge(new Date(0));
		patient.setMatriculeCnam("1234567890");
		patient.setApci(true);
		patient.setApciAffection("Diabète insulinodépendant");

		OrdonnancePdfLine line = new OrdonnancePdfLine();
		line.setMedicament("Paracétamol 1 g");
		line.setFrequence("3 fois par jour");
		line.setDuree("5 jours");
		OrdonnancePdfRequest request = new OrdonnancePdfRequest();
		request.setLines(Collections.singletonList(line));
		request.setApci(true);

		byte[] pdf = new MedicalPdfService().buildOrdonnance(doctor, patient, request);
		try (PDDocument document = PDDocument.load(pdf)) {
			String text = new PDFTextStripper().getText(document);
			assertTrue(text.contains("Mohamed Amine Ben Abdallah El Hammami")
					|| text.contains("Ben Abdallah El Hammami Mohamed Amine"), text);
			assertTrue(text.contains("(56 ans)"), text);
			assertTrue(text.contains("Cardiologue"), text);
			assertTrue(text.contains("Ancien interne des hôpitaux de Tunis"), text);
			assertTrue(text.contains("Avenue Habib Bourguiba"), text);
			assertTrue(text.contains("5080 Teboulba"), text);
			assertTrue(text.contains("Code 12/34567"), text);
			assertTrue(text.contains("Ordre n° 98765"), text);
			assertTrue(text.contains("1234567890"), text);
			assertTrue(text.contains("ORDONNANCE APCI"), text);
			assertTrue(text.contains("Diabète insulinodépendant"), text);

			// mvn test -Dletterhead.png=<file> also saves page 1 as an image, to look at the layout.
			String png = System.getProperty("letterhead.png");
			if (png != null) {
				ImageIO.write(new PDFRenderer(document).renderImageWithDPI(0, 110), "png", new File(png));
			}
		}
	}
}
