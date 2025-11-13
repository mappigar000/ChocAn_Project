// Edited by Jarl Evanson, Garett, Bradley Hicks, and Gates Arnold

package chocAn;

import java.util.List;

import dataCenter.Member;

public class MemberReport {
    public final Member member;
	public final List<UtilizedService> utilizedServices;

	public static class UtilizedService {
		public String dateOfService;
		public String providerName;
		public String serviceName;

		public UtilizedService(String dateOfService, String providerName, String serviceName) {
			this.dateOfService = dateOfService;
			this.providerName = providerName;
			this.serviceName = serviceName;
		}
	}
	
	public MemberReport(Member member, List<UtilizedService> utilizedServices) {
		this.member = member;
		this.utilizedServices = utilizedServices;
	}
}
