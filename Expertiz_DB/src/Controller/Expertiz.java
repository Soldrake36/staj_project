package Controller;

public class Expertiz {
	private int id;
	private int customerId;
	private String title;
	private String description;
	private String status;
	private String createdAt; 

	public Expertiz(int id, int customerId, String title, String description, String status, String createdAt) {
		this.id = id;
		this.customerId = customerId;
		this.title = title;
		this.description = description;
		this.status = status;
		this.createdAt = createdAt;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getCustomerId() {
		return customerId;
	}

	public void setCustomerId(int customerId) {
		this.customerId = customerId;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getstatus() {
		return status;
	}

	public void setis_activite(String status) {
		this.status = status;
	}

	public String getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(String createdAt) {
		this.createdAt = createdAt;
	}
}
