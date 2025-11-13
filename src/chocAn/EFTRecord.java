// Edited by Jarl Evanson and Gates Arnold

package chocAn;
// commented on by Lucy Bonhaus

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;

import dataCenter.InvalidFormatException;

public class EFTRecord {
	// stores the provider name, number, and transaction amount
	public String providerName;
	public int providerNumber;
	public double transactionAmount;

// constructor that sets the EFT record to the provider information and transaction amount
	EFTRecord(String providerName, int providerNumber, double transactionAmount) {
		this.providerName = providerName;
		this.providerNumber = providerNumber;
		this.transactionAmount = transactionAmount;
	}
// serializes EFT into a byte buffer
	public void serialize(ByteBuffer buffer) throws InvalidFormatException {
		try {
		//establish length of providername and and bytes in UTF-8
			buffer.putInt(this.providerName.getBytes("UTF-8").length);
			buffer.put(this.providerName.getBytes("UTF-8"));
			//output provider number and transaction amount
			buffer.putInt(this.providerNumber);
			buffer.putDouble(this.transactionAmount);
		} catch(UnsupportedEncodingException e) {
			// if the UTF-8 coding is not supported, throw exception
			throw new InvalidFormatException("UTF-8 encoding is unsupported");
		}
	}
// deserialize bytebuffer into EFT (static method)
	public static EFTRecord deserialize(ByteBuffer buffer) throws InvalidFormatException {
		try {
			// input length of provider name
			int string_size = buffer.getInt();
			// get bytes and return back to string (UTF-8)
        	byte[] nameBytes = new byte[string_size];
        	buffer.get(nameBytes);
        	String providerName = new String(nameBytes, "UTF-8");
          // read provider number and transaction amount              
        	int providerNumber = buffer.getInt();
        	double transactionAmount = buffer.getDouble();
// return new EFT object with new data
			return new EFTRecord(providerName, providerNumber, transactionAmount);
		} catch(UnsupportedEncodingException e) {
			// throw exception if UTF-8 is not supported
			throw new InvalidFormatException("UTF-8 encoding is unsupported");
		}
	} 
// print EFT record 
	void printReport() {
		System.out.println("EFTRecord: \nProvider Name: " + providerName + "\nProvider Number: " + providerNumber + "\nTransaction Amount: " + transactionAmount);
	}
}