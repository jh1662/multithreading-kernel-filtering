public class Task1 {
	public static void main(String[] args) { 	
		//: Setting up by instantiating the classes 
		GoldenStandard goldenStandard = new GoldenStandard();
		//^ to compare with tasks 2, 3, and 4
		Utilities utilities = new Utilities();
		//^ for printing a matrix and a generating matrix
		
		int[][] matrix = utilities.matrixGen();
		//^ generate the 10,000 by 10,000 random matrix
		utilities.printMatrix(matrix, "Randomly generated matrix:");
		//^ prints the initial matrix
		
		System.out.println("Program is now doing the golden standard solution...");
		int[][] matrixResult = goldenStandard.apply(matrix);
		//^ applying one kernel filter one after the other (sharpen then edge-detection) 
		utilities.printMatrix(matrixResult, "Applying Sharpen kernel then Edge-Detection kernel:");
		//^ prints the resulting matrix
		System.out.println("...The golden standard solution has finished");
	}
}

