// Edited by Jarl Evanson and Gates Arnold

package dataCenter;

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class ServiceRecord {
    public final int id;
    public final long saveDateTime;
    public final long providedDate;
    public final int providerNumber;
    public final int memberNumber;
    public final int serviceCode;
    public final String commment;

    private ServiceRecord(
        int id,
        long saveDateTime,
        long providedDate,
        int providerNumber,
        int memberNumber,
        int serviceCode,
        String commment
    ) {
        this.id = id;
        this.saveDateTime = saveDateTime;
        this.providedDate = providedDate;
        this.providerNumber = providerNumber;
        this.memberNumber = memberNumber;
        this.serviceCode = serviceCode;
        this.commment = commment;
    }

    public static ServiceRecord now(
        int id,
        String providedDate,
        int providerNumber,
        int memberNumber,
        int serviceCode,
        String commment
    ) {
        int year = Integer.parseUnsignedInt(providedDate.substring(6, 10));
        int month = Integer.parseUnsignedInt(providedDate.substring(0, 2));
        int day = Integer.parseUnsignedInt(providedDate.substring(3, 5));

        return new ServiceRecord(
            id,
            Instant.now().getEpochSecond(), 
            LocalDate.of(year, month, day).toEpochDay(), 
            providerNumber, 
            memberNumber, 
            serviceCode, 
            commment
        );
    }

    public String providedDateFormatted() {
        LocalDate date = LocalDate.ofEpochDay(this.providedDate);

        StringBuilder builder = new StringBuilder();
        builder.append(date.getMonthValue());
        if(builder.length() == 1) {
            builder.insert(0, '0');
        }
        builder.append('-');
        builder.append(date.getDayOfMonth());
        if(builder.length() == 4) {
            builder.insert(3, '0');
        }
        builder.append('-');
        builder.append(date.getYear());
        while(builder.length() < 10) {
            builder.insert(6, '0');
        }
        return builder.toString();
    }

    public String saveDateTimeFormatted() {
        Instant instant = Instant.ofEpochSecond(this.saveDateTime);
        LocalDateTime time = LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));

        StringBuilder builder = new StringBuilder(11);
        builder.append(time.getMonthValue());
        if(builder.length() == 1) {
            builder.insert(0, '0');
        }
        builder.append('-');
        builder.append(time.getDayOfMonth());
        if(builder.length() == 4) {
            builder.insert(3, '0');
        }
        builder.append('-');
        builder.append(time.getYear());
        while(builder.length() < 10) {
            builder.insert(6, '0');
        }
        builder.append(' ');
        builder.append(time.getHour());
        if(builder.length() == 12) {
            builder.insert(3, '0');
        }
        builder.append(':');
        builder.append(time.getMinute());
        if(builder.length() == 15) {
            builder.insert(3, '0');
        }
        builder.append(':');
        builder.append(time.getSecond());
        if(builder.length() == 18) {
            builder.insert(3, '0');
        }
        return builder.toString();
    }

    public void serialize(ByteBuffer buffer) throws InvalidFormatException {
        try {
            buffer.putInt(this.id);
            
            buffer.putLong(this.saveDateTime);
            buffer.putLong(this.providedDate);

            buffer.putInt(this.providerNumber);
            buffer.putInt(this.memberNumber);
            buffer.putInt(this.serviceCode);

            buffer.putInt(this.commment.getBytes("UTF-8").length);
            buffer.put(this.commment.getBytes("UTF-8"));
        } catch(UnsupportedEncodingException e) {
            throw new InvalidFormatException("UTF-8 encoding is unsupported");
        }
    }

    public static ServiceRecord deserialize(ByteBuffer buffer) throws InvalidFormatException {
        try {
            int id = buffer.getInt();

            long saveDateTime = buffer.getLong();
            long providedDate = buffer.getLong();

            int providerNumber = buffer.getInt();
            int memberNumber = buffer.getInt();
            int serviceCode = buffer.getInt();

            int commentSize = buffer.getInt();
            byte[] commentBytes = new byte[commentSize];
            buffer.get(commentBytes);
            String comments = new String(commentBytes, "UTF-8");
            
            return new ServiceRecord(id, saveDateTime, providedDate, providerNumber, memberNumber, serviceCode, comments);
        } catch(UnsupportedEncodingException e) {
            throw new InvalidFormatException("UTF-8 encoding is unsupported");
        } 
    }
}