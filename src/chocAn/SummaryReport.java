//Edited by Jarl Evanson and Gates Arnold

package chocAn;

import java.util.List;

public class SummaryReport {
	public final List<ProviderData> providerData;
	
	public final int totalUniqueProviders;
	public final int totalConsultations;
	public final double overallFee;

	public static class ProviderData {
		public String providerName;
		public int providerNumber;
		public int consulationCount;
		public double totalFees;

		ProviderData(String providerName, int providerNumber, int consulationCount, double totalFees) {
			this.providerName = providerName;
			this.providerNumber = providerNumber;
			this.consulationCount = consulationCount;
			this.totalFees = totalFees;
		}
	}
	
	public SummaryReport(
		List<ProviderData> providerData, 
		int totalProviders, 
		int totalConsultations, 
		double overallFee
	) {
		this.providerData = providerData;

		this.totalUniqueProviders = providerData.size();
		this.totalConsultations = totalConsultations;
		this.overallFee = overallFee;
	}
}
