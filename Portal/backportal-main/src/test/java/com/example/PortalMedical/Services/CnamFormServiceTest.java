package com.example.PortalMedical.Services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.Date;

import javax.imageio.ImageIO;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

import com.example.PortalMedical.DTO.DocumentPdfRequest;
import com.example.PortalMedical.enteties.PatientEntity;
import com.example.PortalMedical.enteties.UserEntity;

/** The official CNAM forms come back complete (all pages) with the app's values written in. */
class CnamFormServiceTest {

	private final CnamFormService service = new CnamFormService();

	private UserEntity doctor() {
		UserEntity doctor = new UserEntity();
		doctor.setPrenom("Amir");
		doctor.setNom("Gafsi");
		doctor.setCodeCnam("121212");
		return doctor;
	}

	private PatientEntity patient() {
		PatientEntity patient = new PatientEntity();
		patient.setPrenom("Mohamed Amine");
		patient.setNom("Ben Abdallah");
		patient.setAge(new Date(0));
		patient.setNumtelephone("25252525");
		patient.setMatriculeCnam("1234567890");
		patient.setApci(true);
		patient.setApciAffection("Diabète insulinodépendant");
		return patient;
	}

	@Test
	void demandeApci() throws Exception {
		DocumentPdfRequest request = new DocumentPdfRequest();
		request.setApciCode("05");
		request.setApciObservation("Patient diabétique depuis 2019, HbA1c 9,2 %.\nTraitement envisagé : insuline basale.\nSuivi trimestriel clinique et biologique.");
		check(service.buildDemandeApci(doctor(), patient(), request), 2, "apci", "Amir Gafsi", "Mohamed Amine Ben Abdallah",
				"Diabète insulinodépendant", "insuline basale");
	}

	@Test
	void bulletinSoins() throws Exception {
		DocumentPdfRequest request = new DocumentPdfRequest();
		request.setDesignation("C");
		request.setHonoraires("45,000");
		request.setBulletinApci(true);
		request.setApciCode("05");
		check(service.buildBulletinSoins(doctor(), patient(), request), 2, "bs", "Mohamed Amine Ben Abdallah", "45,000",
				"25252525");
	}

	private void check(byte[] pdf, int pages, String name, String... expected) throws Exception {
		try (PDDocument document = PDDocument.load(pdf)) {
			assertEquals(pages, document.getNumberOfPages());
			String text = new PDFTextStripper().getText(document);
			for (String value : expected) {
				assertTrue(text.contains(value), value + " missing");
			}
			// mvn test -Dcnam.png=<folder> also saves each page as an image, to check the boxes.
			String folder = System.getProperty("cnam.png");
			if (folder != null) {
				PDFRenderer renderer = new PDFRenderer(document);
				for (int i = 0; i < pages; i++) {
					ImageIO.write(renderer.renderImageWithDPI(i, 144), "png", new File(folder, name + "-" + (i + 1) + ".png"));
				}
			}
		}
	}
}
