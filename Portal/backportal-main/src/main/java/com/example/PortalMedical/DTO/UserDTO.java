
package com.example.PortalMedical.DTO;

import java.sql.Date;

import javax.persistence.Column;

import com.example.PortalMedical.enteties.Gouvernerats;
import com.example.PortalMedical.enteties.Role;
import com.example.PortalMedical.enteties.Specialite;
import com.example.PortalMedical.enteties.Genre;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


public class UserDTO {

    private long id;
    private String nom;
    private String prenom;
    private Date age ;
    private String cin ;
    private Role role ;
    private String email;
    private String pays;
    private Gouvernerats gouvernerat;
	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	private String password;
    private Date creationDate;
    private String numtelephone;

    /** For a secretary: id of the doctor who created her account (null for other roles). */
    private Long medecinId;

    /** For a doctor: the specialty, sent as its slug (e.g. "cardiologue"). */
    private Specialite specialite;

    /** Doctors' letterhead (see UserEntity). */
    private String adresseCabinet;
    private String codeCnam;
    private String numeroOrdre;
    private String titres;

    public String getAdresseCabinet() {
        return adresseCabinet;
    }

    public void setAdresseCabinet(String adresseCabinet) {
        this.adresseCabinet = adresseCabinet;
    }

    public String getCodeCnam() {
        return codeCnam;
    }

    public void setCodeCnam(String codeCnam) {
        this.codeCnam = codeCnam;
    }

    public String getNumeroOrdre() {
        return numeroOrdre;
    }

    public void setNumeroOrdre(String numeroOrdre) {
        this.numeroOrdre = numeroOrdre;
    }

    public String getTitres() {
        return titres;
    }

    public void setTitres(String titres) {
        this.titres = titres;
    }

    public Specialite getSpecialite() {
        return specialite;
    }

    public void setSpecialite(Specialite specialite) {
        this.specialite = specialite;
    }

    public Long getMedecinId() {
        return medecinId;
    }

    public void setMedecinId(Long medecinId) {
        this.medecinId = medecinId;
    }

    private int codepostal;
    private String ville;
	private Genre sexe ;
	public long getId() {
		return id;
	}
	public void setId(long id) {
		this.id = id;
	}
	public String getNom() {
		return nom;
	}
	public void setNom(String nom) {
		this.nom = nom;
	}
	public String getPrenom() {
		return prenom;
	}
	public void setPrenom(String prenom) {
		this.prenom = prenom;
	}
	public Date getAge() {
		return age;
	}
	public void setAge(Date age) {
		this.age = age;
	}
	public String getCin() {
		return cin;
	}
	public void setCin(String cin) {
		this.cin = cin;
	}
	public Role getRole() {
		return role;
	}
	public void setRole(Role role) {
		this.role = role;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getPays() {
		return pays;
	}
	public void setPays(String pays) {
		this.pays = pays;
	}
	public Gouvernerats getGouvernerat() {
		return gouvernerat;
	}
	public void setGouvernerat(Gouvernerats gouvernerat) {
		this.gouvernerat = gouvernerat;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public Date getCreationDate() {
		return creationDate;
	}
	public void setCreationDate(Date creationDate) {
		this.creationDate = creationDate;
	}
	public String getNumtelephone() {
		return numtelephone;
	}
	public void setNumtelephone(String numtelephone) {
		this.numtelephone = numtelephone;
	}
	public int getCodepostal() {
		return codepostal;
	}
	public void setCodepostal(int codepostal) {
		this.codepostal = codepostal;
	}
	public String getVille() {
		return ville;
	}
	public void setVille(String ville) {
		this.ville = ville;
	}
	public Genre getSexe() {
		return sexe;
	}
	public void setSexe(Genre sexe) {
		this.sexe = sexe;
	}
	public UserDTO() {
		super();
		// TODO Auto-generated constructor stub
	}

	

}

