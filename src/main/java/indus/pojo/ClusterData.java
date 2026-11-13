package indus.pojo;

import java.util.List;

public class ClusterData {

	private String clusterName;
	private String updatedClusterName;
	private String description;
	private String updatedDescription;
	private String deleteReason;
	private List<DistrictData> districts;

	public List<DistrictData> getDistricts() {
		return districts;
	}

	public void setDistricts(List<DistrictData> districts) {
		this.districts = districts;
	}

	public String getClusterName() {
		return clusterName;
	}

	public void setClusterName(String clusterName) {
		this.clusterName = clusterName;
	}

	public String getUpdatedClusterName() {
		return updatedClusterName;
	}

	public void setUpdatedClusterName(String updatedClusterName) {
		this.updatedClusterName = updatedClusterName;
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
