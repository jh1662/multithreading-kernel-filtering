//: imports
import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicIntegerArray;

public class Utilities {
	public Scanner scanner = new Scanner(System.in);
	
	private int[][] fill(int[][] matrix) {
		Random rand = new Random();
		//^ random integer generator
		//* fill matrix with random integers (0-9)
		for (int yAxis = 0; yAxis < matrix.length; yAxis++) {
			for (int xAxis = 0; xAxis < matrix[0].length; xAxis++) {
				matrix[yAxis][xAxis] = rand.nextInt(10);
				//^ assign random integer to subjected element 
			}
		}
		return matrix;
	}
	private int[] sameMatrixes(int[][] matrix1, int[][] matrix2) {
		int [][] matrixResult = new int[matrix1.length][matrix1[0].length];
		//^ set-up for the subtraction proof
		//* {-1,0} means same, otherwise matrixes are not the same.
		//* {-2,0} means different dimensions.
		//: subtraction proof
		if ( (matrix1.length != matrix2.length) || (matrix1[0].length != matrix2[0].length) ) { return new int[] {-2,0}; }
		//^ check dimensions
		for (int yAxis = 0; yAxis < matrix1.length; yAxis++) {
			for (int xAxis = 0; xAxis < matrix1.length; xAxis++) {
				matrixResult[yAxis][xAxis] = matrix1[yAxis][xAxis] - matrix2[yAxis][xAxis];
				//^ subtract each individual element value from the corresponding one from the other matrix at a time
			}
		} 
		//printMatrix(matrixResult, "subtraction proof (a simple subtraction between both matrixes):");
		//^ print the subtraction proof
		
		//: check the subtraction proof
		for (int yAxis = 0; yAxis < matrix1.length; yAxis++) {
			for (int xAxis = 0; xAxis < matrix1.length; xAxis++) {
				if (matrixResult[yAxis][xAxis] != 0) { return new int[] {yAxis,xAxis}; }
				//^ return location of first non-identical element value
			}
		}
		return new int[] {-1,0};
		//^ executes if matrixes are identical 
	}
	
	public String compareMatrixies(int[][] matrix1, int[][] matrix2) {
		int[] result = sameMatrixes( matrix1, matrix2);
		//^ set-up
		if (result[0] == -2) {return "non-identical matrixes - matrix dimensions are different";}
		else if (result[0] == -1) {return "both matrixes are identical in both: dimensions and elements' value";}
		else {return String.format("non-identical matrixes - atleast one element's value is unequal. First unequal at [%d][%d]",result[0],result[1]);}
	}
	public int[][] matrixGen() { return fill(new int[10000][10000]); }
	//^ setting up matrix's dimensions (10,000x10,000) and generating it.
	//^ Other developers can easily manipulate matrix's size in the "new int[][]".
	public void printMatrix(int[][] matrix, String name) {
		//* printing matrices with descriptions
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
	public int getProcessingEleCount() {
		//: set-up
		int availableCount = Runtime.getRuntime().availableProcessors()-1;
		//^ informative to user (non-important).
		//^ 1 less to take the main thread into account
		boolean validCount = false;
		int userCount = 0;
		//^ '0' is a placeholder, method will always return an integer above 0
		
		while(!validCount) {
			//* gets a valid input (integer above 0) from user
			System.out.println( String.format("Java runtime have %d available effective processing elements (minus the main thread)", availableCount) );
			System.out.println("How many processing elements do you want for this operation?");
			if (!this.scanner.hasNextInt()) {
				System.out.println("Error encounted on human counterpart: invalid input - input must be an integer");
				this.scanner.next();
				continue;
			}
			userCount = this.scanner.nextInt();
			if( userCount < 1) {
				//* too few
				System.out.println("Error encounted on human counterpart: invalid input - (integer) input must be positive");
				this.scanner.next();
				continue;
			}
			if( userCount > availableCount) {
				System.out.println("Error encounted on human counterpart: invalid input - processor count higher than effective maximum");
				this.scanner.next();
				continue;
			}
			//: success
			System.out.println("Human counterpart compliant");
			validCount = true; 
		}
		
		//: success
		//this.scanner.close();
		return userCount;
	}
	public int[][] convertAtomicArrToInt2D(AtomicIntegerArray[] atomicArray) { 
		int[][] matrix = new int[atomicArray.length][atomicArray[0].length()]; 
		//^ set-up
		for (int yAxis = 0; yAxis < atomicArray.length; yAxis++) { 
			//^ though the 'AtomicIntegerArray' array
			for (int xAxis = 0; xAxis < atomicArray[0].length(); xAxis++) { 
				//^ though the 'AtomicIntegerArray' array
				matrix[yAxis][xAxis] = atomicArray[yAxis].get(xAxis);
			}
		}
		return matrix;
	}
	public void executionTime(long startTime) {
		long endTime = System.nanoTime();
		//^ end execution time
		long executionTime = endTime - startTime;
		//^ calculate execution time
		//: prints the execution time
		System.out.println("Execution time in nanoseconds, milliseconds, and seconds respectfully: VVV");
		System.out.println(executionTime+", "+(executionTime / 1000000)+", "+(executionTime / 1000000000));
	}
}
