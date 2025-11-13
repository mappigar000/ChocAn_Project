// Edited by Jarl Evanson and Gates Arnold

package dataCenter;

import java.nio.ByteBuffer;

public class Member extends Entity {
    public final int number;
    public final Status status;
    public final double balance;

    public static enum Status {
        Valid,
        Suspended,
    }

    public Member(int number, String name, String streetAddress, String city, String state, int zipcode, Status status, double balance) throws InvalidStateException {
        super(name, streetAddress, city, state, zipcode);
        if(number % 1000_000_000 != number) {
            throw new InvalidStateException("Member number must be less than or equal to 9 digits");
        }
    
        this.number = number;
        this.status = status;
        this.balance = balance;
    }

    public void serialize(ByteBuffer buffer) throws InvalidFormatException {
        super.serialize(buffer);

        buffer.putInt(number);
        buffer.putInt(this.status.ordinal());
        buffer.putDouble(balance);
	}

	public static Member deserialize(ByteBuffer buffer) throws InvalidFormatException {
        Entity entity = Entity.deserializeSelf(buffer);

		try {
            int number = buffer.getInt();            

            int statusInt = buffer.getInt();
            Status status;
            if(statusInt == Status.Valid.ordinal()) {
                status = Status.Valid;
            } else if(statusInt == Status.Suspended.ordinal()) {
                status = Status.Suspended;
            } else {
                throw new InvalidFormatException("Invalid serialized status");
            }

            double balance = buffer.getDouble();

            return new Member(number, entity.name, entity.streetAddress, entity.city, entity.state, entity.zipcode, status, balance);
		} catch (InvalidStateException e) {
            throw new InvalidFormatException("Encoded name is too long");
        }
	} 
}