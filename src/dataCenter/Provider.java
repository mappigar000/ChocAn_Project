//Edited by Jarl Evanson and Gates Arnold

package dataCenter;

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;

public class Provider extends Entity {
    public final int number;
    public final String password;

    public Provider(int number, String name, String streetAddress, String city, String state, int zipcode, String password) throws InvalidStateException {
        super(name, streetAddress, city, state, zipcode);
        if(number % 1000_000_000 != number) {
            throw new InvalidStateException("Provider number must be less than or equal to 9 digits");
        }

        this.number = number;
        this.password = password;
    }

    public void serialize(ByteBuffer buffer) throws InvalidFormatException {
        super.serialize(buffer);

        try {
            buffer.putInt(number);

			buffer.putInt(this.password.getBytes("UTF-8").length);
			buffer.put(this.password.getBytes("UTF-8"));

		} catch(UnsupportedEncodingException e) {
			throw new InvalidFormatException("UTF-8 encoding is unsupported");
		}
	}

	public static Provider deserialize(ByteBuffer buffer) throws InvalidFormatException {
        Entity entity = Entity.deserializeSelf(buffer);

		try {
            int number = buffer.getInt();

            int passwordSize = buffer.getInt();
            byte[] passwordBytes = new byte[passwordSize];
            buffer.get(passwordBytes);
            String password = new String(passwordBytes, "UTF-8");

            return new Provider(number, entity.name, entity.streetAddress, entity.city, entity.state, entity.zipcode, password);
		} catch (InvalidStateException e) {
            throw new InvalidFormatException("Encoded name is too long");
        } catch(UnsupportedEncodingException e) {
			throw new InvalidFormatException("UTF-8 encoding is unsupported");
		}
	} 
}