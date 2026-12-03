package indus.business;

import java.util.List;

import org.testng.Assert;

import indus.pageobjects.admin.Circle;
import indus.pageobjects.admin.Cluster;
import indus.pageobjects.admin.District;
import indus.pageobjects.admin.National;
import indus.pageobjects.admin.Site;
import indus.pojo.CircleData;
import indus.pojo.ClusterData;
import indus.pojo.DistrictData;
import indus.pojo.NationalData;
import indus.utils.TestDataUtil;

/**
 * Coordinates top-down Geography hierarchy provisioning, JSON lookups,
 * and bottom-up cascade verification across National -> Circle -> Cluster -> District -> Site.
 */
public class GeographyHierarchyManager {

	private final National national;
	private final Circle circle;
	private final Cluster cluster;
	private final District district;
	private final Site site;
	private final NationalManager nationalManager;
	private final CircleManager circleManager;
	private final ClusterManager clusterManager;
	private final DistrictManager districtManager;
	private final SiteManager siteManager;

	public GeographyHierarchyManager(National national, Circle circle, Cluster cluster, District district, Site site,
			NationalManager nationalManager, CircleManager circleManager, ClusterManager clusterManager,
			DistrictManager districtManager, SiteManager siteManager) {
		this.national = national;
		this.circle = circle;
		this.cluster = cluster;
		this.district = district;
		this.site = site;
		this.nationalManager = nationalManager;
		this.circleManager = circleManager;
		this.clusterManager = clusterManager;
		this.districtManager = districtManager;
		this.siteManager = siteManager;
	}

	/** Creates and verifies a full 5-tier National -> Circle -> Cluster -> District -> Site chain. */
	public void verifyFullCascadeLifecycle(String natName, String cirName, String clusName, String distName,
			String siteName) {
		boolean cleanedUp = false;
		try {
			nationalManager.createRecord(natName, "Synthetic National parent");
			national.goToNational();
			Assert.assertTrue(national.isNationalPresent("Title", natName), "National root must be created");

			circleManager.createRecord(cirName, "Synthetic Circle child", natName);
			circle.goToCircle();
			Assert.assertTrue(circle.isCirclePresent("Title", cirName), "Circle child must be created");

			clusterManager.createRecord(clusName, "Synthetic Cluster child", cirName);
			cluster.goToCluster();
			Assert.assertTrue(cluster.isClusterPresent("Title", clusName), "Cluster child must be created");

			districtManager.createRecord(distName, "Synthetic District child", clusName);
			district.goToDistrict();
			Assert.assertTrue(district.isDistrictPresent("Title", distName), "District child must be created");

			siteManager.createRecord(siteName, "Synthetic Site leaf", clusName, distName);
			site.goToSite();
			Assert.assertTrue(site.isSitePresent("Title", siteName), "Site leaf must be created");

			cleanupChainBottomUp(siteName, distName, clusName, cirName, natName, "Cascade cleanup");

			site.goToSite();
			Assert.assertFalse(site.isSitePresent("Title", siteName), "Site leaf must be removed");
			national.goToNational();
			Assert.assertFalse(national.isNationalPresent("Title", natName), "National root must be removed");
			cleanedUp = true;
		} finally {
			if (!cleanedUp) {
				cleanupChainBottomUp(siteName, distName, clusName, cirName, natName, "Finally cascade cleanup");
			}
		}
	}

	public void cleanupChainBottomUp(String siteName, String distName, String clusName, String cirName,
			String natName, String reason) {
		siteManager.deleteIfPresent(siteName, reason);
		districtManager.deleteIfPresent(distName, reason);
		clusterManager.deleteIfPresent(clusName, reason);
		circleManager.deleteIfPresent(cirName, reason);
		nationalManager.deleteIfPresent(natName, reason);
	}

	public String findClusterForDistrict(String districtTitle) {
		for (NationalData nat : loadHierarchy()) {
			if (nat.getCircles() == null) continue;
			for (CircleData cir : nat.getCircles()) {
				if (cir.getClusters() == null) continue;
				for (ClusterData clus : cir.getClusters()) {
					if (clus.getDistricts() == null) continue;
					for (DistrictData dist : clus.getDistricts()) {
						if (districtTitle.equals(dist.getDistrictName())) {
							return clus.getClusterName();
						}
					}
				}
			}
		}
		return null;
	}

	public String findCircleForCluster(String clusterTitle) {
		for (NationalData nat : loadHierarchy()) {
			if (nat.getCircles() == null) continue;
			for (CircleData cir : nat.getCircles()) {
				if (cir.getClusters() == null) continue;
				for (ClusterData clus : cir.getClusters()) {
					if (clusterTitle.equals(clus.getClusterName())) {
						return cir.getCircleName();
					}
				}
			}
		}
		return null;
	}

	public String findCircleForDistrict(String districtTitle) {
		String clusTitle = findClusterForDistrict(districtTitle);
		return clusTitle != null ? findCircleForCluster(clusTitle) : null;
	}

	public String findNationalForCircle(String circleTitle) {
		for (NationalData nat : loadHierarchy()) {
			if (nat.getCircles() == null) continue;
			for (CircleData cir : nat.getCircles()) {
				if (circleTitle.equals(cir.getCircleName())) {
					return nat.getNationalName();
				}
			}
		}
		return null;
	}

	public String findNationalForCluster(String clusterTitle) {
		String cirTitle = findCircleForCluster(clusterTitle);
		return cirTitle != null ? findNationalForCircle(cirTitle) : null;
	}

	public String findNationalForDistrict(String districtTitle) {
		String cirTitle = findCircleForDistrict(districtTitle);
		return cirTitle != null ? findNationalForCircle(cirTitle) : null;
	}

	private List<NationalData> loadHierarchy() {
		return TestDataUtil.getGeographyHierarchy("geographyHierarchy.json");
	}
}
