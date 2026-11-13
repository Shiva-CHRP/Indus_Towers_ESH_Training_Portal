package indus.pojo;

import java.util.List;

public class CircleData {

	private String circleName;
	private String updatedCircleName;
	private String description;
	private String updatedDescription;
	private String deleteReason;
	private List<ClusterData> clusters;

	public List<ClusterData> getClusters() {
		return clusters;
	}

	public void setClusters(List<ClusterData> clusters) {
		this.clusters = clusters;
	}

	public String getCircleName() {
		return circleName;
	}

	public void setCircleName(String circleName) {
		this.circleName = circleName;
	}

	public String getUpdatedCircleName() {
		return updatedCircleName;
	}

	public void setUpdatedCircleName(String updatedCircleName) {
		this.updatedCircleName = updatedCircleName;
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
