package indus.pojo;

import java.util.List;

public class DistrictData {

	private String districtName;
	private String updatedDistrictName;
	private String description;
	private String updatedDescription;
	private String deleteReason;
	private List<SiteData> sites;

	public List<SiteData> getSites() {
		return sites;
	}

	public void setSites(List<SiteData> sites) {
		this.sites = sites;
	}

	public String getDistrictName() {
		return districtName;
	}

	public void setDistrictName(String districtName) {
		this.districtName = districtName;
	}

	public String getUpdatedDistrictName() {
		return updatedDistrictName;
	}

	public void setUpdatedDistrictName(String updatedDistrictName) {
		this.updatedDistrictName = updatedDistrictName;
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
