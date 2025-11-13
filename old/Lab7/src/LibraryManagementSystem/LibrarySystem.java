package LibraryManagementSystem;  

public class LibrarySystem{
	public static void main(String args[]){
		Student MrD = new Student();
		MrD.name = "Mr. Dong";
		Student MrZ = new Student();
		MrZ.name = "Mr. Zaman";
		Book basic = new Book();
		basic.title = "Java Basics";
		Book advanced = new Book();
		advanced.title = "Advanced Java";
		
		if(basic.isAvailable) {
			MrD.addBook(basic);
			System.out.println(MrD.name + " borrowed " + basic.title + ".");
		}
		else {
			System.out.println(basic.title + " is not available.");
		}
		if(basic.isAvailable) {
			MrZ.addBook(basic);
			System.out.println(MrZ.name + " borrowed " + basic.title + ".");
		}
		else {
			System.out.println(basic.title + " is not available.");
		}
		if(advanced.isAvailable) {
			MrZ.addBook(advanced);
			System.out.println(MrZ.name + " borrowed " + advanced.title + ".");
		}
		else {
			System.out.println(advanced.title + " is not available.");
		}
	}
}