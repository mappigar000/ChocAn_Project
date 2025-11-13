// Edited by Bradley Hicks and Jarl Evanson

package chocAn;

import java.io.IOException;

import dataCenter.InvalidFormatException;

public class Main {

	public static void main(String[] args) {
		String saveFolder = "save_data";

		int argIndex = 0;

		while(argIndex < args.length) {
			if(args[argIndex].equals("--save-folder")) {
				if(argIndex + 1 >= args.length) {
					System.out.println("--save-folder requires a path");
					return;
				}
				saveFolder = args[argIndex + 1];
				argIndex += 2;
			} else {
				System.out.println('\"' + args[argIndex] + "\" is not a valid argument");
				return;
			}
		}

		try {
			ChocAn system = new ChocAn(saveFolder);
			system.loadDataCenter();

			system.generateDummyData();

			runGUI(system);

			system.saveDataCenter();;
		} catch(IOException e) {
			System.out.println("IOException: " + e);
		} catch(InvalidFormatException e) {
			System.err.println("InvalidFormatException: " + e);
		}
	}

	public static void runGUI(ChocAn system) {
		GuiTerminal terminal = new GuiTerminal(system);

		terminal.run();
	}
}