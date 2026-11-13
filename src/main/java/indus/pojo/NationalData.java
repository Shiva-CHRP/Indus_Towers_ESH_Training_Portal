package indus.pojo;

import java.util.List;

public class NationalData {

	private String nationalName;
	private String updatedNationalName;
	private String description;
	private String updatedDescription;
	private String deleteReason;
	private List<CircleData> circles;

	public List<CircleData> getCircles() {
		return circles;
	}

	public void setCircles(List<CircleData> circles) {
		this.circles = circles;
	}

	public String getNationalName() {
		return nationalName;
	}

	public void setNationalName(String nationalName) {
		this.nationalName = nationalName;
	}

	public String getUpdatedNationalName() {
		return updatedNationalName;
	}

	public void setUpdatedNationalName(String updatedNationalName) {
		this.updatedNationalName = updatedNationalName;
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
