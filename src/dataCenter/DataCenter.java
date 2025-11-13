// Edited by Jarl Evanson, Bradley Hicks and Gates Arnold

package dataCenter;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.BufferOverflowException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * This class acts as our primary store of all object manipulated during the course of a program.
 * It handles loading our data at the beginning of a session and saving our data at the end of a session.
 * 
 * Anything that is persisted goes in the database.
 */
public class DataCenter {
    private final Path storeDirectory;

    // Registry
    private HashMap<Integer, Service> services;
    private HashMap<Integer, Member> members;
    private int lastMemberIdAllocated = 0;
    private HashMap<Integer, Provider> providers;
    private int lastProviderIdAllocated = 0;

    // Records
    private ArrayList<ServiceRecord> records;

    // Logins
    private HashMap<String, String> managerLogins;
    private HashMap<String, String> operatorLogins;
    
    private static final String servicesFilename = "services.choc";
    private static final String membersFilename = "members.choc";
    private static final String providersFilename = "providers.choc";

    private static final String serviceRecordsFilename = "service_records.choc";

    private static final String managerLoginsFilename = "manager_logins.choc";
    private static final String operatorLoginsFilename = "operator_logins.choc";

    private boolean loaded;

    /**
     * This class serves to signal when an invalid service code is used
     * in the database.
     */
    public class InvalidServiceCodeException extends Exception {
		private InvalidServiceCodeException(int serviceCode) {
			super(serviceCode + " is not a valid service code");
		}
	}

    /**
     * This class serves to signal when an invalid member number is used
     * in the database.
     */
	public class InvalidMemberNumberException extends Exception {
		private InvalidMemberNumberException(int memberNumber) {
			super(memberNumber + " is not a valid member number");
		}
	}

    /**
     * This class serves to signal when an invalid provider number is used
     * in the database.
     */
	public class InvalidProviderNumberException extends Exception {
		private InvalidProviderNumberException(int providerNumber) {
			super(providerNumber + " is not a valid provider number");
		}
	}

    /**
     * Sets up a basic {@link dataCenter.DataCenter}, initializing the internals.
     * 
     * This does not load the saved data.
     */
    public DataCenter() {
        this.services = new HashMap<Integer, Service>();
        this.members = new HashMap<Integer, Member>();
        this.providers = new HashMap<Integer, Provider>();
        this.records = new ArrayList<ServiceRecord>();

        this.managerLogins = new HashMap<String, String>();
        this.operatorLogins = new HashMap<String, String>();

        this.storeDirectory = null;

        this.loaded = false;
    }

    /**
     * Sets up a basic {@link dataCenter.DataCenter}, initializing the internals.
     * 
     * This does not load the saved data.
     * 
     * @param storeDirectory String path that references the directory in which the saved data is stored or loaded.
     */
    public DataCenter(String storeDirectory) {
        this.services = new HashMap<Integer, Service>();
        this.members = new HashMap<Integer, Member>();
        this.providers = new HashMap<Integer, Provider>();
        this.records = new ArrayList<ServiceRecord>();

        this.managerLogins = new HashMap<String, String>();
        this.operatorLogins = new HashMap<String, String>();

        if(storeDirectory != null) {
            this.storeDirectory = Paths.get(storeDirectory);
        } else {
            this.storeDirectory = null;
        }

        this.loaded = false;
    }

    /**
     * The main function that initiates all other load functions.
     * 
     * @throws IOException Thrown when an IO error happens
     * @throws InvalidFormatException Thrown when the saved data is in an invalid format
     */
    public void load() throws IOException, InvalidFormatException {
        if(this.storeDirectory == null) {
            return;
        }
        if(this.loaded) {
            throw new RuntimeException("DataCenter should not be loaded multiple times");
        }

        this.loaded = true;

        ByteBuffer buffer = ByteBuffer.allocate(32 * 1024);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        this.loadServices(buffer);
        this.loadMembers(buffer);
        this.loadProviders(buffer);

        this.loadRecords(buffer);

        this.loadLogin(this.managerLogins, buffer, DataCenter.managerLoginsFilename);
        this.loadLogin(this.operatorLogins, buffer, DataCenter.operatorLoginsFilename);
    }

    /**
     * Loads all the stored Services from a file.
     * 
     * @param buffer The buffer we use to amortize the IO
     * 
     * @throws IOException Thrown when an IO error happens
     * @throws InvalidFormatException Thrown when the saved data is in an invalid format
     */
    public void loadServices(ByteBuffer buffer) throws IOException, InvalidFormatException {
        try {
            FileChannel serviceChannel = FileChannel.open(this.storeDirectory.resolve(DataCenter.servicesFilename), StandardOpenOption.CREATE);

            while(serviceChannel.position() != serviceChannel.size()) {
                int bytesRead = serviceChannel.read(buffer);
                if(bytesRead == -1) {
                    break;
                }
                buffer.flip();

                try {
                    while(true) {
                        Service service = Service.deserialize(buffer);
                        
                        this.services.put(service.code, service);
                    }
                } catch(BufferUnderflowException e) {
                    buffer.compact();
                }
            }
        } catch(NoSuchFileException e) {} 
        if(buffer.position() != 0) {
            throw new InvalidFormatException('\"' + DataCenter.servicesFilename + "\" contains truncated records");
        }
    }

    /**
     * Loads all the stored Members from a file.
     * 
     * @param buffer The buffer we use to amortize the IO
     * 
     * @throws IOException Thrown when an IO error happens
     * @throws InvalidFormatException Thrown when the saved data is in an invalid format
     */
    public void loadMembers(ByteBuffer buffer) throws IOException, InvalidFormatException {
        try {
            FileChannel memberChannel = FileChannel.open(this.storeDirectory.resolve(DataCenter.membersFilename), StandardOpenOption.CREATE);

            int bytesRead = memberChannel.read(buffer);
            if(bytesRead == -1) {
                return;
            }

            try {
                buffer.flip();
                this.lastMemberIdAllocated = buffer.getInt();
                buffer.compact();
            } catch(BufferUnderflowException e) {
                throw new InvalidFormatException('\"' + DataCenter.membersFilename + "\" has an invalid format");
            }

            do {
                buffer.flip();
                try {
                    while(true) {
                        Member member = Member.deserialize(buffer);
                        
                        this.members.put(member.number, member);
                    }
                } catch(BufferUnderflowException e) {
                    buffer.compact();
                }
                bytesRead = memberChannel.read(buffer);
                if(bytesRead == -1) {
                    break;
                }
            } while(memberChannel.position() != memberChannel.size());
        } catch(NoSuchFileException e) {}
        if(buffer.position() != 0) {
            throw new InvalidFormatException('\"' + DataCenter.membersFilename + "\" contains truncated records");
        }
    }

    /**
     * Loads all the stored Providers from a file.
     * 
     * @param buffer The buffer we use to amortize the IO
     * 
     * @throws IOException Thrown when an IO error happens
     * @throws InvalidFormatException Thrown when the saved data is in an invalid format
     */
    public void loadProviders(ByteBuffer buffer) throws IOException, InvalidFormatException {
        try {
            FileChannel providerChannel = FileChannel.open(this.storeDirectory.resolve(DataCenter.providersFilename), StandardOpenOption.CREATE);

            int bytesRead = providerChannel.read(buffer);
            if(bytesRead == -1) {
                return;
            }

            try {
                buffer.flip();
                this.lastProviderIdAllocated = buffer.getInt();
                buffer.compact();
            } catch(BufferUnderflowException e) {
                throw new InvalidFormatException('\"' + DataCenter.providersFilename + "\" has an invalid format");
            }

            do {
                bytesRead = providerChannel.read(buffer);

                buffer.flip();
                try {
                    while(true) {
                        Provider provider = Provider.deserialize(buffer);
                        
                        this.providers.put(provider.number, provider);
                    }
                } catch(BufferUnderflowException e) {
                    buffer.compact();
                }
            } while(providerChannel.position() != providerChannel.size());
        } catch(NoSuchFileException e) {}
        if(buffer.position() != 0) {
            throw new InvalidFormatException('\"' + DataCenter.providersFilename + "\" contains truncated records");
        }
    }

    /**
     * Loads all the stored ServiceRecords from a file.
     * 
     * @param buffer The buffer we use to amortize the IO
     * 
     * @throws IOException Thrown when an IO error happens
     * @throws InvalidFormatException Thrown when the saved data is in an invalid format
     */
    public void loadRecords(ByteBuffer buffer) throws IOException, InvalidFormatException {
        try {
            FileChannel recordChannel = FileChannel.open(this.storeDirectory.resolve(DataCenter.serviceRecordsFilename), StandardOpenOption.CREATE);

            do {
                recordChannel.read(buffer);
                
                buffer.flip();
                try {
                    while(true) {
                        ServiceRecord record = ServiceRecord.deserialize(buffer);
                        this.records.add(record);
                    }
                } catch (BufferUnderflowException e) {
                    buffer.compact();
                }
            } while(recordChannel.position() != recordChannel.size());
        } catch(NoSuchFileException e) {}
        if(buffer.position() != 0) {
            throw new InvalidFormatException('\"' + DataCenter.serviceRecordsFilename + "\" contains truncated records");
        }
    }

    /**
     * Loads logins into `logins` from `fileName`.
     * 
     * @param logins The hashmap to load the logins into.
     * @param buffer The buffer we use to amortize the IO
     * @param fileName The name of the file to load the logins from
     * 
     * @throws IOException Thrown when an IO error happens
     * @throws InvalidFormatException Thrown when the saved data is in an invalid format
     */
    public void loadLogin(HashMap<String, String> logins, ByteBuffer buffer, String fileName) throws IOException, InvalidFormatException {
        try {
            FileChannel loginChannel = FileChannel.open(this.storeDirectory.resolve(fileName), StandardOpenOption.CREATE);

            while(loginChannel.position() != loginChannel.size()) {
                int bytesRead = loginChannel.read(buffer);
                if(bytesRead == -1) {
                    break;
                }
                buffer.flip();

                try {
                    while(true) {
                        int usernameSize = buffer.getInt();
                        byte[] usernameBytes = new byte[usernameSize];
                        buffer.get(usernameBytes);
                        String username = new String(usernameBytes, "UTF-8");

                        int passwordSize = buffer.getInt();
                        byte[] passwordBytes = new byte[passwordSize];
                        buffer.get(passwordBytes);
                        String password = new String(passwordBytes, "UTF-8");
                        
                        logins.put(username, password);
                    }
                } catch(BufferUnderflowException e) {
                    buffer.compact();
                }
            }
        } catch(NoSuchFileException e) {} 
        if(buffer.position() != 0) {
            throw new InvalidFormatException('\"' + fileName + "\" contains trunctation");
        }
    }

    /**
     * Saves all of the data stored in `DataCenter`.
     * 
     * @throws IOException
     * @throws InvalidFormatException
     */
    public void save() throws IOException, InvalidFormatException {
        if(this.storeDirectory == null) {
            return;
        }

        try {
            Files.createDirectory(this.storeDirectory);
        } catch(FileAlreadyExistsException e) {}

        ByteBuffer buffer = ByteBuffer.allocate(32 * 1024);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        this.saveServices(buffer);
        this.saveMembers(buffer);
        this.saveProviders(buffer);

        this.saveRecords(buffer);

        this.saveLogin(this.managerLogins, buffer, DataCenter.managerLoginsFilename);
        this.saveLogin(this.operatorLogins, buffer, DataCenter.operatorLoginsFilename);
    }

    /** 
     * Saves Services into a file
     * 
     * @param buffer Use to amortize the cost of IO
     * 
     * @throws IOException
     * @throws InvalidFormatException
     */
    public void saveServices(ByteBuffer buffer) throws IOException, InvalidFormatException {
        try {
            FileChannel serviceChannel = FileChannel.open(
                this.storeDirectory.resolve(DataCenter.servicesFilename),
                StandardOpenOption.WRITE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.CREATE
            );

            Set<Integer> usernameSet = this.services.keySet();
            Iterator<Integer> usernames = usernameSet.iterator();

            while(usernames.hasNext()) {
                int code = usernames.next();
                Service service = this.services.get(code);

                int trys = 0;

                while(true) {
                    int positionBefore = buffer.position();
                    try {
                        service.serialize(buffer);
                        break;
                    } catch(BufferOverflowException e) {
                        buffer.position(positionBefore);
                        buffer.flip();
                        serviceChannel.write(buffer);
                        buffer.compact();
                    }

                    trys += 1;
                    if(trys == 10) {
                        throw new IllegalArgumentException("service entry is too long");
                    }
                }
            }

            while(buffer.position() != 0) {
                buffer.flip();
                serviceChannel.write(buffer);
                buffer.compact();
            }
        } catch(NoSuchFileException e) {}
    }

    /** 
     * Saves Members into a file
     * 
     * @param buffer Use to amortize the cost of IO
     * 
     * @throws IOException
     * @throws InvalidFormatException
     */
    public void saveMembers(ByteBuffer buffer) throws IOException, InvalidFormatException {
        try {
            FileChannel memberChannel = FileChannel.open(
                this.storeDirectory.resolve(DataCenter.membersFilename),
                StandardOpenOption.WRITE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.CREATE
            );

            buffer.putInt(this.lastMemberIdAllocated);

            Set<Integer> memberNumberSet = this.members.keySet();
            Iterator<Integer> memberNumbers = memberNumberSet.iterator();

            while(memberNumbers.hasNext()) {
                int memberNumber = memberNumbers.next();
                Member member = this.members.get(memberNumber);

                int trys = 0;

                while(true) {
                    int positionBefore = buffer.position();
                    try {
                        member.serialize(buffer);
                        break;
                    } catch(BufferOverflowException e) {
                        buffer.position(positionBefore);
                        buffer.flip();
                        memberChannel.write(buffer);
                        buffer.compact();
                    }

                    trys += 1;
                    if(trys == 10) {
                        throw new IllegalArgumentException("member entry is too long");
                    }
                }
            }

            while(buffer.position() != 0) {
                buffer.flip();
                memberChannel.write(buffer);
                buffer.compact();
            }
        } catch(NoSuchFileException e) {}
    }

    /** 
     * Saves Providers into a file
     * 
     * @param buffer Use to amortize the cost of IO
     * 
     * @throws IOException
     * @throws InvalidFormatException
     */
    public void saveProviders(ByteBuffer buffer) throws IOException, InvalidFormatException {
        try {
            FileChannel providerChannel = FileChannel.open(
                this.storeDirectory.resolve(DataCenter.providersFilename),
                StandardOpenOption.WRITE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.CREATE
            );

            buffer.putInt(this.lastProviderIdAllocated);

            Set<Integer> providerNumberSet = this.providers.keySet();
            Iterator<Integer> providerNumbers = providerNumberSet.iterator();

            while(providerNumbers.hasNext()) {
                int providerNumber = providerNumbers.next();
                Provider provider = this.providers.get(providerNumber);

                int trys = 0;

                while(true) {
                    int positionBefore = buffer.position();
                    try {
                        provider.serialize(buffer);
                        break;
                    } catch(BufferOverflowException e) {
                        buffer.position(positionBefore);
                        buffer.flip();
                        providerChannel.write(buffer);
                        buffer.compact();
                    }

                    trys += 1;
                    if(trys == 10) {
                        throw new IllegalArgumentException("provider entry is too long");
                    }
                }
            }

            while(buffer.position() != 0) {
                buffer.flip();
                providerChannel.write(buffer);
                buffer.compact();
            }
        } catch(NoSuchFileException e) {}
    }

    /** 
     * Saves ServiceRecords into a file
     * 
     * @param buffer Use to amortize the cost of IO
     * 
     * @throws IOException
     * @throws InvalidFormatException
     */
    public void saveRecords(ByteBuffer buffer) throws IOException, InvalidFormatException {
        FileChannel recordChannel = FileChannel.open(
            this.storeDirectory.resolve(DataCenter.serviceRecordsFilename),
            StandardOpenOption.WRITE,
            StandardOpenOption.TRUNCATE_EXISTING,
            StandardOpenOption.CREATE
        );

        int recordIndex = 0;

        while(recordIndex < this.records.size()) {
            int positionbefore = buffer.position();
            try {
                this.records.get(recordIndex).serialize(buffer);
                recordIndex += 1;
            } catch(BufferOverflowException e) {
                buffer.position(positionbefore);
                buffer.flip();
                recordChannel.write(buffer);
                buffer.compact();
            }
        }

        while(buffer.position() != 0) {
            buffer.flip();
            recordChannel.write(buffer);
            buffer.compact();
        }
    }

    /** Saves logins into the file specified by the provided name
     * 
     * @param logins The hashmap of logins to save
     * @param buffer Used to amortize IO
     * @param fileName The location to write to save the logins.
     * @throws IOException
     * @throws InvalidFormatException
     */
    public void saveLogin(HashMap<String, String> logins, ByteBuffer buffer, String fileName) throws IOException, InvalidFormatException {
        try {
            FileChannel loginChannel = FileChannel.open(
                this.storeDirectory.resolve(fileName),
                StandardOpenOption.WRITE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.CREATE
            );

            Set<String> usernameSet = logins.keySet();
            Iterator<String> usernames = usernameSet.iterator();

            while(usernames.hasNext()) {
                String username = usernames.next();
                String password = logins.get(username);

                int trys = 0;

                while(true) {
                    int positionBefore = buffer.position();
                    try {
                        buffer.putInt(username.getBytes("UTF-8").length);
                        buffer.put(username.getBytes("UTF-8"));
                        buffer.putInt(password.getBytes("UTF-8").length);
                        buffer.put(password.getBytes("UTF-8"));
                        break;
                    } catch(BufferOverflowException e) {
                        buffer.position(positionBefore);
                        buffer.flip();
                        loginChannel.write(buffer);
                        buffer.compact();
                    } catch(UnsupportedEncodingException e) {
                        throw new InvalidFormatException("UTF-8 encoding is unsupported");
                    }

                    trys += 1;
                    if(trys == 10) {
                        throw new IllegalArgumentException("Login is too long");
                    }
                }
            }

            while(buffer.position() != 0) {
                buffer.flip();
                loginChannel.write(buffer);
                buffer.compact();
            }
        } catch(NoSuchFileException e) {}
    }

    /**
     * Adds a new set of manager credentials
     * 
     * @param username The username for the new login
     * @param password The password for the new login
     */
    public void addManagerLogin(String username, String password) {
        if(this.managerLogins.putIfAbsent(username, password) != null) {
            throw new IllegalArgumentException();
        }
    }

    /**
     * Updates existing manager credentials
     * 
     * @param username The credential set to update
     * @param password The new password
     */
    public void updateManagerLogin(String username, String password) {
        if(!this.managerLogins.containsKey(username)) {
            throw new IllegalArgumentException();
        }
        this.managerLogins.put(username, password);
    }

    /**
     * Returns the password associated with the username.
     * 
     * @param username The username for which we are looking for the password
     * @return The password associated with the provided username
     */
    public String lookupManagerLogin(String username) {
        String password = this.managerLogins.get(username);
        if(password == null) {
            throw new IllegalArgumentException();
        }
        return password;
    }

    /**
     * Adds a new set of operator credentials
     * 
     * @param username The username for the new login
     * @param password The password for the new login
     */
    public void addOperatorLogin(String username, String password) {
        if(this.operatorLogins.putIfAbsent(username, password) != null) {
            throw new IllegalArgumentException();
        }
    }

    /**
     * Updates existing operator credentials 
     * 
     * @param username The username for the credential set
     * @param password The password for the credential set
     */
    public void updateOperatorLogin(String username, String password) {
        if(!this.operatorLogins.containsKey(username)) {
            throw new IllegalArgumentException();
        }
        this.operatorLogins.put(username, password);
    }

    /**
     * Returns the password associated with the username.
     * 
     * @param username The username for which we are looking for the password
     * @return The password associated with the provided username
     */
    public String lookupOperatorLogin(String username) {
        String password = this.operatorLogins.get(username);
        if(password == null) {
            throw new IllegalArgumentException();
        }
        return password;
    }

    /**
     * Updates existing provider credentials
     * 
     * @param providerNumber Unique identifier of which provider credentials we are updating
     * @param password The new password
     */
    public void updateProviderLogin(int providerNumber, String password) {
        if(!this.providers.containsKey(providerNumber)) {
            throw new IllegalArgumentException();
        }
        Provider old = this.providers.get(providerNumber); 
        
        try {
            this.providers.put(providerNumber, new Provider(providerNumber, old.name, old.streetAddress, old.city, old.state, old.zipcode, password)); 
        } catch (InvalidStateException e) {
            throw new IllegalStateException();
        }
    }

    /**
     * Returns the password associated with the provider number
     * 
     * @param providerNumber The provider for which we are looking for the password
     * @return The password associated with the provided username
     */
    public String lookupProviderLogin(int providerNumber) {
        String password = this.providers.get(providerNumber).password;
        if(password == null) {
            throw new IllegalArgumentException();
        }
        return password;
    }

    /**
     * Adds a new ServiceRecord to the dataCenter
     * 
     * @param providedDate The date on which the service was provided
     * @param providerNumber The number of the provider who carried out the service
     * @param memberNumber The number of the member who received the service
     * @param serviceCode The code for the service that was received
     * @param commment Any comments about the service
     * @return An integer representing the serviceRecord
     */
    public int addServiceRecord(String providedDate, int providerNumber, int memberNumber, int serviceCode, String commment) {
        int new_id = this.records.size();
        ServiceRecord new_record = ServiceRecord.now(new_id, providedDate, providerNumber, memberNumber, serviceCode, commment); 
        int insert_pos = this.binSearch(new_record.saveDateTime);

        this.records.add(insert_pos, new_record);

        return new_id;
    }

    /**
     * Returns a ServiceRecord given its id
     * 
     * @param id The id of the ServiceRecord we are looking for
     * @return The ServiceRecord associated with the provided id
     */
    public ServiceRecord lookupServiceRecord(int id) {
        return this.records.get(id);
    }

    /**
     * Returns all ServiceRecords that have occurred within `days` of now.
     * 
     * @param days The number of days to look back for ServiceRecords
     * @return A list of all of the ServiceRecords in the requested timespan
     */
    public List<ServiceRecord> serviceRecordsWithin(long days) {
        if(days == 0) {
            return this.records.subList(0, 0);
        } else if(days < 0) {
            throw new IllegalArgumentException("negative values are illegal");
        }

        long firstDay = LocalDate.now(ZoneId.of("UTC")).minusDays(days).toEpochDay();
        int index = this.binSearch(firstDay);
        while(index > 0 && !(this.records.get(index - 1).saveDateTime > firstDay)) {
            index -= 1;
        }

        return this.records.subList(index, this.records.size());
    }

    private int binSearch(long searchDate) {
        int low = 0;
        int high = this.records.size() - 1;

        while (low < high) {
            int mid = low + (high - low) / 2;

            ServiceRecord tmp = this.records.get(mid);

            if(searchDate == tmp.saveDateTime) {
                return mid;
            } else if(searchDate > tmp.saveDateTime) {
                low = mid + 1;
            } else if(searchDate < tmp.saveDateTime) {
                high = mid - 1;
            }
        }

        return low;
    }

    /**
     * Adds a new member to the dataCenter
     * 
     * @param name The name of the member
     * @param streetAddress The street address of the member
     * @param city The city of the member
     * @param state The state of the member
     * @param zipcode The zipcode of the member
     * @return The associated key of the new member.
     */
    public int addMember(String name, String streetAddress, String city, String state, int zipcode) {
        this.lastMemberIdAllocated += 1;
        int memberNumber = this.lastMemberIdAllocated;

        try {
            this.members.put(memberNumber, new Member(memberNumber, name, streetAddress, city, state, zipcode, Member.Status.Valid, 0));
        } catch(InvalidStateException e) {
            throw new RuntimeException("Unreachable");
        }

        return memberNumber;
    }

    /**
     * Returns a Member's information given their id.
     * 
     * @param memberNumber The number of the member we are looking for
     * @return The member associated with `memberNumber`
     * @throws InvalidMemberNumberException If the memberNumber isn't a valid member
     */
    public Member lookupMember(int memberNumber) throws InvalidMemberNumberException {
        if(!this.members.containsKey(memberNumber)) {
            throw new InvalidMemberNumberException(memberNumber);
        }

        return this.members.get(memberNumber);
    }

    /**
     * Updates an existing member's information
     * 
     * @param memberNumber The id of the member
     * @param name The name of the member
     * @param streetAddress The street address of the member
     * @param city The city of the member
     * @param state The state of the member
     * @param zipcode The zipcode of the member
     * @throws InvalidMemberNumberException If the provided member number isn't a valid member number
     */
    public void updateMember(int memberNumber, String name, String streetAddress, String city, String state, int zipcode) throws InvalidMemberNumberException {
        if(!this.members.containsKey(memberNumber)) {
            throw new InvalidMemberNumberException(memberNumber);
        }

        try {
            this.members.put(memberNumber, new Member(memberNumber, name, streetAddress, city, state, zipcode, this.members.get(memberNumber).status, this.members.get(memberNumber).balance));
        } catch(InvalidStateException e) {
            throw new RuntimeException("Unreachable");
        }
    }

    /**
     * Deletes the member information associated with the provided number
     * 
     * @param memberNumber The number of the member to delete
     * @throws InvalidMemberNumberException If the provided member number isn't a valid member number
     */
    public void deleteMember(int memberNumber) throws InvalidMemberNumberException {
        if(!this.members.containsKey(memberNumber)) {
            throw new InvalidMemberNumberException(memberNumber);
        }

        this.members.remove(memberNumber);
    }

    /**
     * Adds a new provider to the dataCenter
     * 
     * @param name The name of the provider
     * @param streetAddress The street address of the provider
     * @param city The city of the provider
     * @param state The state of the provider
     * @param zipcode The zipcode of the provider
     * @return The associated key of the new provider.
     */
    public int addProvider(String name, String streetAddress, String city, String state, int zipcode) {
        this.lastProviderIdAllocated += 1;
        int providerNumber = this.lastProviderIdAllocated;

        try {
            this.providers.put(providerNumber, new Provider(providerNumber, name, streetAddress, city, state, zipcode, streetAddress));
        } catch(InvalidStateException e) {
            throw new RuntimeException("Unreachable");
        }

        return providerNumber;
    }

    /**
     * Returns a Provider's information given their id.
     * 
     * @param providerNumber The number of the provider we are looking for
     * @return The provider associated with `providerNumber`
     * @throws InvalidProviderNumberException If the provided provider number isn't a valid provider number
     */
    public Provider lookupProvider(int providerNumber) throws InvalidProviderNumberException {
        if(!this.providers.containsKey(providerNumber)) {
            throw new InvalidProviderNumberException(providerNumber);
        }

        return this.providers.get(providerNumber);
    }

    /**
     * Updates an existing provider's information
     * 
     * @param providerNumber The number associated with the provider
     * @param name The name of the provider
     * @param streetAddress The street address of the provider
     * @param city The city of the provider
     * @param state The state of the provider
     * @param zipcode The zipcode of the provider
     * @throws InvalidProviderNumberException If the provided provider number isn't a valid provider number
     */
    public void updateProvider(int providerNumber, String name, String streetAddress, String city, String state, int zipcode) throws InvalidProviderNumberException {
        if(!this.providers.containsKey(providerNumber)) {
            throw new InvalidProviderNumberException(providerNumber);
        }

        try {
            this.providers.put(providerNumber, new Provider(providerNumber, name, streetAddress, city, state, zipcode, this.providers.get(providerNumber).password));
        } catch(InvalidStateException e) {
            throw new RuntimeException("Unreachable");
        }
    }

    /**
     * Deletes provider information associated with the provided number
     * 
     * @param providerNumber The number of the provider to delete
     * @throws InvalidProviderNumberException If the provided provider number isn't a valid provider number
     */
    public void deleteProvider(int providerNumber) throws InvalidProviderNumberException {
        if(!this.providers.containsKey(providerNumber)) {
            throw new InvalidProviderNumberException(providerNumber);
        }

        this.providers.remove(providerNumber);
    }

    /**
     * Adds a new service to the DataCenter
     * 
     * @param service The service to add to the dataCenter
     */
    public void addService(Service service) {
        this.services.put(service.code, service);
    }

    /**
     * Returns the Service associated with the provided code
     * 
     * @param code The code associated with the Service we are looking up
     * @return The service associated with the code we were provided
     * @throws InvalidServiceCodeException If the provided service code isn't a valid service code
     */
    public Service lookupService(int code) throws InvalidServiceCodeException {
        if(!this.services.containsKey(code)) {
            throw new InvalidServiceCodeException(code);
        }
        
        return this.services.get(code);
    }

    /**
     * Returns all of the services in the dataCenter
     * 
     * @return All of the services in the dataCenter
     */
    public Collection<Service> getAllServices() {
        return this.services.values();
    }
}