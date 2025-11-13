//Edited by Bradley Hicks and Garrett and Lucy and Matthew

package chocAn;

import dataCenter.DataCenter;
import dataCenter.Service;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

public class DirectoryHandler {
	private DataCenter dataCenter;

	public DirectoryHandler(DataCenter dataCenter) {
        this.dataCenter = dataCenter;
    }
	
	public void addService(Service s) {
		this.dataCenter.addService(s);
	}

	public int findServiceCode(String serviceName) {
	    for (Service service : this.dataCenter.getAllServices()) {
	    	if(service.serviceName == serviceName ) {
	    		return service.code;
	    	}
        }
		return -1;
	}

	public List<Service> requestPublicDirectory() {
		Service[] services = new Service[this.dataCenter.getAllServices().size()];

		int i = 0;
		for(Service service: this.dataCenter.getAllServices()) {
			services[i] = service;
			i++;
		}

		Arrays.sort(services);

		return new ArrayList<Service>(Arrays.asList(services));
	}
}
