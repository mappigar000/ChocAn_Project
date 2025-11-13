// Edited by Jarl Evanson and Gates Arnold

package dataCenter;

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;

public class Service implements Comparable<Service> {
    public final int code;
    public final String serviceName;
    public final double fee;

    public Service(int code, String name, double fee) throws InvalidStateException {
        if(code >= 1_000_000) {
            throw new InvalidStateException("Service codes must be 6 digits");
        }

        this.code = code;
        this.serviceName = name;
        this.fee = fee;
    }

    public void serialize(ByteBuffer buffer) throws InvalidFormatException {
		try {
            buffer.putInt(this.code);

			buffer.putInt(this.serviceName.getBytes("UTF-8").length);
			buffer.put(this.serviceName.getBytes("UTF-8"));

			buffer.putDouble(this.fee);
		} catch(UnsupportedEncodingException e) {
			throw new InvalidFormatException("UTF-8 encoding is unsupported");
		}
	}

	public static Service deserialize(ByteBuffer buffer) throws InvalidFormatException {
		try {
            int code = buffer.getInt();

            int serviceNameSize = buffer.getInt();
            byte[] serviceNameBytes = new byte[serviceNameSize];
            buffer.get(serviceNameBytes);
            String serviceName = new String(serviceNameBytes, "UTF-8");

            double fee = buffer.getDouble();

			return new Service(code, serviceName, fee);
		} catch(UnsupportedEncodingException e) {
			throw new InvalidFormatException("UTF-8 encoding is unsupported");
		} catch (InvalidStateException e) {
            throw new InvalidFormatException("Encoded name is too long");
        }
	}

    @Override
    public int compareTo(Service arg0) {
        if(this.serviceName.compareTo(arg0.serviceName) != 0) {
            return this.serviceName.compareTo(arg0.serviceName);
        } else if(Integer.compare(this.code, arg0.code) != 0) {
            return Integer.compare(this.code, arg0.code);
        } else {
            return 0;
        }
    } 
}