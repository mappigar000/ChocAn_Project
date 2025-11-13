// Edited by Jarl Evanson

package dataCenter;

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;

public class Entity {
    public final String name;
    public final String streetAddress;
    public final String city;
    public final String state;
    public final int zipcode;

    Entity(String name, String streetAddress, String city, String state, int zipcode) throws InvalidStateException {
        if(zipcode % 100000 != zipcode) {
            throw new InvalidStateException("Zip codes must be less than or equal to 5 digits");
        }

        this.name = name;
        this.streetAddress = streetAddress;
        this.city = city;
        this.state = state;
        this.zipcode = zipcode;
    }

    protected void serialize(ByteBuffer buffer) throws InvalidFormatException {
		try {
			buffer.putInt(this.name.getBytes("UTF-8").length);
			buffer.put(this.name.getBytes("UTF-8"));

			buffer.putInt(this.streetAddress.getBytes("UTF-8").length);
			buffer.put(this.streetAddress.getBytes("UTF-8"));

			buffer.putInt(this.city.getBytes("UTF-8").length);
			buffer.put(this.city.getBytes("UTF-8"));

			buffer.putInt(this.state.getBytes("UTF-8").length);
			buffer.put(this.state.getBytes("UTF-8"));

			buffer.putInt(this.zipcode);
		} catch(UnsupportedEncodingException e) {
			throw new InvalidFormatException("UTF-8 encoding is unsupported");
		}
	}

	protected static Entity deserializeSelf(ByteBuffer buffer) throws InvalidFormatException {
		try {
            int nameSize = buffer.getInt();
            byte[] nameBytes = new byte[nameSize];
            buffer.get(nameBytes);
            String name = new String(nameBytes, "UTF-8");

            int streetAddressSize = buffer.getInt();
            byte[] streetAddressBytes = new byte[streetAddressSize];
            buffer.get(streetAddressBytes);
            String streetAddress = new String(streetAddressBytes, "UTF-8");

            int citySize = buffer.getInt();
            byte[] cityBytes = new byte[citySize];
            buffer.get(cityBytes);
            String city = new String(cityBytes, "UTF-8");

            int stateSize = buffer.getInt();
            byte[] stateBytes = new byte[stateSize];
            buffer.get(stateBytes);
            String state = new String(stateBytes, "UTF-8");

            int zipcode = buffer.getInt();
            return new Entity(name, streetAddress, city, state, zipcode);
		} catch(UnsupportedEncodingException e) {
			throw new InvalidFormatException("UTF-8 encoding is unsupported");
		} catch (InvalidStateException e) {
            throw new InvalidFormatException("Serialized Entity is invalid");
        }
	} 
}