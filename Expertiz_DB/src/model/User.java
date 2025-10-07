package model;

import java.sql.Timestamp;

public class User {
	private int id;
	private String username;
	private String fullname;
	private String tcno;
	private String posta;
	private String tel;
	private String role;
	private boolean is_activite;
	private Timestamp createdAt;
	private Timestamp lastLoginAt;

	public User(int id, String username, String fullName, String tcno, String posta, String tel, String role, boolean is_activite,
			Timestamp createdAt) {
		this.id = id;
		this.username = username;
		this.fullname = fullName;
		this.tcno = tcno;
		this.posta = posta;
		this.tel = tel;
		this.role = role;
		this.is_activite = is_activite;
		this.createdAt = createdAt;
	}

	public int getid() {
		return id;
	}

	public void setid(int id) {
		this.id = id;
	}

	public String getusername() {
		return username;
	}

	public void setusername(String username) {
		this.username = username;
	}

	public String getfullname() {
		return fullname;
	}

	public void setfullname(String fullname) {
		this.fullname = fullname;
	}
	
	public String gettcno() {
		return tcno;
	}

	public void settcno(String tcno) {
		this.tcno = tcno;
	}
	public String getposta() {
		return posta;
	}

	public void setposta(String posta) {
		this.posta = posta;
	}
	
	public String gettel() {
		return tel;
	}

	public void settel(String tel) {
		this.tel = tel;
	}

	public String getrole() {
		return role;
	}

	public void setrole(String role) {
		this.role = role;
	}

	public boolean getis_activite() {
		return is_activite;
	}

	public void setis_activite(boolean is_activite) {
		this.is_activite = is_activite;
	}

	public Timestamp getcreatedAt() {
		return createdAt;
	}

	public void setcreatedAt(Timestamp createdAt) {
		this.createdAt = createdAt;
	}

	public Timestamp getlastLoginAt() {
		return lastLoginAt;
	}

	public void setlastLoginAt(Timestamp lastLoginAt) {
		this.lastLoginAt = lastLoginAt;
	}

}
