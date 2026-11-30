package com.example.PortalMedical.DTO;

/**
 * Content typed by the doctor for a certificate or a letter. Each document uses only its own fields:
 * certificat médical (repos, note), certificat d'aptitude (profession, etatSante, note),
 * lettre à un confrère (recipient, recipientSpecialty, subject, resume, request).
 */
public class DocumentPdfRequest {

	private String repos;
	private String note;
	private String profession;
	private String etatSante;
	private String recipient;
	private String recipientSpecialty;
	private String subject;
	private String resume;
	private String request;

	// Official CNAM forms (CnamFormService): demande d'admission en APCI and bulletin de soins
	private String apciDiagnostic;
	private String apciCode;
	private String apciObservation;
	private String designation;
	private String honoraires;
	private boolean bulletinApci;

	public String getApciDiagnostic() {
		return apciDiagnostic;
	}

	public void setApciDiagnostic(String apciDiagnostic) {
		this.apciDiagnostic = apciDiagnostic;
	}

	public String getApciCode() {
		return apciCode;
	}

	public void setApciCode(String apciCode) {
		this.apciCode = apciCode;
	}

	public String getApciObservation() {
		return apciObservation;
	}

	public void setApciObservation(String apciObservation) {
		this.apciObservation = apciObservation;
	}

	public String getDesignation() {
		return designation;
	}

	public void setDesignation(String designation) {
		this.designation = designation;
	}

	public String getHonoraires() {
		return honoraires;
	}

	public void setHonoraires(String honoraires) {
		this.honoraires = honoraires;
	}

	public boolean isBulletinApci() {
		return bulletinApci;
	}

	public void setBulletinApci(boolean bulletinApci) {
		this.bulletinApci = bulletinApci;
	}

	public String getRepos() {
		return repos;
	}

	public void setRepos(String repos) {
		this.repos = repos;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public String getProfession() {
		return profession;
	}

	public void setProfession(String profession) {
		this.profession = profession;
	}

	public String getEtatSante() {
		return etatSante;
	}

	public void setEtatSante(String etatSante) {
		this.etatSante = etatSante;
	}

	public String getRecipient() {
		return recipient;
	}

	public void setRecipient(String recipient) {
		this.recipient = recipient;
	}

	public String getRecipientSpecialty() {
		return recipientSpecialty;
	}

	public void setRecipientSpecialty(String recipientSpecialty) {
		this.recipientSpecialty = recipientSpecialty;
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getResume() {
		return resume;
	}

	public void setResume(String resume) {
		this.resume = resume;
	}

	public String getRequest() {
		return request;
	}

	public void setRequest(String request) {
		this.request = request;
	}
}
