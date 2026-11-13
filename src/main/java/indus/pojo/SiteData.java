package indus.pojo;

public class SiteData {

	private String siteName;
	private String updatedSiteName;
	private String description;
	private String updatedDescription;
	private String deleteReason;

	public String getSiteName() {
		return siteName;
	}

	public void setSiteName(String siteName) {
		this.siteName = siteName;
	}

	public String getUpdatedSiteName() {
		return updatedSiteName;
	}

	public void setUpdatedSiteName(String updatedSiteName) {
		this.updatedSiteName = updatedSiteName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getUpdatedDescription() {
		return updatedDescription;
	}

	public void setUpdatedDescription(String updatedDescription) {
		this.updatedDescription = updatedDescription;
	}

	public String getDeleteReason() {
		return deleteReason;
	}

	public void setDeleteReason(String deleteReason) {
		this.deleteReason = deleteReason;
	}
}
