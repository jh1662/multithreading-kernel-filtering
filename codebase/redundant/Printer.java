package redundant;


import java.util.Arrays;

public class Printer {
	public void printMatrix(int[][] matrix, String name) {
		//* DEVELOPER ONLY (printing matrices with descriptions)
		System.out.println(name);
		//^ print name/description of matrix
		for (int yAxis = 0; yAxis < matrix.length; yAxis++) {
			//* print the actual matrix
			System.out.println( Arrays.toString(matrix[yAxis]) );
		}
		System.out.println("# END MATRIX PRINT #");
		//^ Notify that current print has ended.
		//^ Easily differentiate from other print jobs 
	}
}
