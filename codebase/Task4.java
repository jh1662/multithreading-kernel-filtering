//: all relevant imports
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Arrays;
import java.util.Scanner;

public class Task4 {
	private static Utilities utilities = new Utilities();
	//^ for printing matrixes and generating matrixes
	private static Task4ThreadPool threadPool;
	//^ stores the thread pool instance in the main class as they must be in the same thread to reflect
	//^ the master node in the Thread-per-Node Model,
	private static int[][] matrix;
	//^ stores randomly generated matrix then used for the result of the Thread-per-Node solution
	private static int[][] goldenStandardMatrix;
	//^ stores the matrix result of the golden solution
	private static int[][] unformatted;
	//^ stores the jagged array from each kernel application
	private static int failureRate;
	//^ stores failure rate in the main "Task4" class to be passed to the worker node constructor
	//^ as a parameter/argument.
	
	public static void main(String[] args) {
		failureRate = Task4.inputFailureRate(utilities.scanner);
		//^ get failure rate from user.
		//^ Cannot open 2 scanners (even with "scanner.close()") so had to use the utilities scanner.
		threadPool = new Task4ThreadPool( utilities.getProcessingEleCount(), failureRate );
		//^ instantiate the thread pool with an appropriate number of sub-threads determined by user
		GoldenStandard goldenStandard = new GoldenStandard();
		
		Task4.matrix = Task4.utilities.matrixGen();
		//^ generate the matrix of random numbers (0-9)
		//Task4.utilities.printMatrix(matrix, "Randomly generated matrix:");
		//^ prints the generated matrix (in a user-friendly manner)
		
		long startTime;
		//^ to store start time to time execution speeds
		
		System.out.println("Starting golden standard solution:");
		startTime = System.nanoTime();
		//^ get current time
		Task4.goldenStandardMatrix = goldenStandard.apply(matrix);
		//^ golden solution calculates result and gets caught into 'goldenStandardMatrix' field
		System.out.println("Finished golden standard solution.");
		Task4.utilities.executionTime(startTime);
		//^ calculates and displays execution duration time based on started time
		//Task4.utilities.printMatrix(goldenStandardMatrix, "Resulting matrix from the golden standard solution:");
		
		System.out.println("Starting compute cluster solution:");	
		startTime = System.nanoTime();
		while (true) {
			//* To simulate possible MPI message corruptions disrupting the final error.
			//: Record initial matrix dimensions for the normalization parts
			int martix1stDimentsion = matrix.length;
			int martix2ndDimentsion = matrix[0].length;
			
			//: apply sharpen kernel and normalize result
			Task4.unformatted = Task4.applyKernel(Task4.matrix, 1);
			System.out.println("=== compute cluster solution - Sharpen kernel application applied ===");
			Task4.matrix = Task4.normalization(Task4.unformatted, martix1stDimentsion, martix2ndDimentsion);
			System.out.println("=== compute cluster solution - applied matrix normalized (1 of 2) ===");
			
			//: apply edge-detection kernel and normalize result
			Task4.unformatted = Task4.applyKernel(Task4.matrix, 2);
			System.out.println("=== compute cluster solution - Edge-detection kernel application applied ===");
			Task4.matrix = Task4.normalization(Task4.unformatted, martix1stDimentsion, martix2ndDimentsion);
			System.out.println("=== compute cluster solution - applied matrix normalized (2 of 2) ===");
			
			Task4.poisonPill();
			//^ close all sub-threads
			System.out.println("compute cluster solution - Poison Pills administered");
			//: output result and duration time
			System.out.println("Total time of compute cluster solution:");
			Task4.utilities.executionTime(startTime);
			//Task4.utilities.printMatrix(Task4.matrix, "Resulting matrix from the compute cluster solution:");
			
			System.out.println("Comparing both solutions:");
			String comparison = Task4.utilities.compareMatrixies(Task4.matrix, goldenStandardMatrix);
			//^ comparison by simple subtractions
			System.out.println(comparison);
			if (comparison == "both matrixes are identical in both: dimensions and elements' value") { break; }
			
			System.out.println("Redoing solution!");
		}
		System.out.println("Comparison successful, program finished.");
	}
	private static int[] sliceIndexByWorkload(int[][] matrix, int start, int end, boolean applyKernel) {
		//* Necessary to minimize workload, instead of giving out whole copies (to nodes), as much as possible
		//* to not exceed the default maximum memory heap leap limit - especially for scaling matrix or
		//* sub-thread count (program scalability).
		//* Can work for both normalized and jagged arrays - for code integrity.
		//: all set-ups initialized to satisfy compiler but initialization should not be part of the returned.
		int startSlice = 0;
		//^ starting sub-array's index
		int endSlice = 0;
		//^ ending sub-array's index
		int startSubArrayIndex = 0; 
		//^ starting index inside the range sub-arrays
		int endSubArrayIndex = 0;
		//^ ending index inside the range sub-arrays
		
		//: determine which sub-arrays are needed and what range inside of them of them
		endSubArrayIndex = end - start;
		//^ assume the the startSubArrayIndex is 0
		for (int index = 0; index < matrix.length; index++) { 
			//* calculates both sub-array start and beginning start range index
			if (start < matrix[index].length) { 
				startSubArrayIndex = start;
				startSlice = index;
				break;
			}
			start -= matrix[index].length;
		}
		endSubArrayIndex += startSubArrayIndex;
		//^ do not assume the the startSubArrayIndex is 0
		for (int index = 0; index < matrix.length; index++) { 
			//* calculates just the sub-array end
			if (end < matrix[index].length) { 
				endSlice = index+1;
				//^ adds 1 because array slicing does not include the ending index in the slice
				break;
			}
			end -= matrix[index].length;
		}
		
		if (applyKernel) {
			//^ only if applying kernels, not normalization.
			//: Make sure matrix part is surrounded with more the matrix for the kernel applications
			//: to give accurate result.
			//: extra comparisons for code integrity - in case developer scales matrix size down.
			if (startSlice != 0) {
				startSlice -= 1;
				//^ adds the values of above matrix sub-array.
				//* Considers the shift in range indexes when pushing elements at the start of the workload.
				int indexShift = matrix[startSlice].length;
				startSubArrayIndex += indexShift;
				endSubArrayIndex += indexShift;
			}
			if (endSlice != matrix.length) {
				endSlice += 1;
				//^ adds the values of above matrix sub-array
			}
		}
		
		return new int[] {startSlice, endSlice, startSubArrayIndex, endSubArrayIndex};
	}
	private static int[][] applyKernel(int[][] matrix, int kernelType){
		int threadCount = Task4.threadPool.threadCount();
		//^ ask thread pool how many sub-threads is it currently handling
		int totalSize = matrix.length * matrix[0].length;
		//^ get element count to calculate distributed workload size
		int sectorSize = totalSize / threadCount;
		//^ calculate distributed workload size
		int[] args;
		
		//: For code integrity purposes - if another developer changes initial matrix size to a very small size (STILL MUST BE ATLEAST 1x1).
		if (sectorSize == 0) {
			//^ happens when there are more sub-threads than initial matrix element count
			sectorSize = 1;
			//^ distribute smallest possible workload
			threadCount = totalSize;
			//^ to not bother giving redundant jobs to the extra sub-threads
		}
		
		//: determines parameter arguments for queued jobs - considers odd elements out from workload divisions and certain sub-thread counts
		for (int index = 0; index < threadCount-1; index++) { 
			//* fills the rest of the thread pool and gives the data to the rest of the threads to do the jobs
			args = sliceIndexByWorkload(matrix, index*sectorSize, ((index+1)*sectorSize)-1, true);
			Task4.threadPool.enqueueJob( new Task4JobKernelApplication(kernelType,Task4.serializeIntArrArr(Arrays.copyOfRange(matrix,args[0],args[1])),args[2],args[3]) );
		}
		if (threadCount > 1) {
			//* to account for the remainder matrix elements after division by number of sub-threads.
			args = sliceIndexByWorkload(matrix, (threadCount-1)*sectorSize,totalSize-1, true);
			Task4.threadPool.enqueueJob( new Task4JobKernelApplication(kernelType,Task4.serializeIntArrArr(Arrays.copyOfRange(matrix,args[0],args[1])),args[2],args[3]) );
		}
		if (threadCount == 1) {
			//* if user/developer wants to use only one sub-thread, for testing or comparison reasons.
			Task4.threadPool.enqueueJob( new Task4JobKernelApplication(kernelType,Task4.serializeIntArrArr(matrix),0,totalSize-1) );
		}
		
		Task4.threadPool.wakeUp();
		//^ activate thread pool to let sub-threads fetch jobs
		
		int[][] result = Arrays.copyOfRange(Task4.deserializeIntArrArr(Task4.threadPool.getResults()),0,threadCount);
		//^ the array slicing is for the edge-detection kernel application as results from last thread pool wake-up will be brought along
		//^ in accordance to the 'code integrity purposes' mentioned in this method.
		
		//: for-loop is for the sharpen kernel application as results will include nulls in accordance to the 'code integrity purposes' mentioned in this method.
		for (int index = 0; index < result.length; index++) { 
			//* For code integrity purposes (same as the previous integrity purposes)
			if (result[index]==null) { return Arrays.copyOfRange(result, 0, index); }
		}
		
		threadPool.clear();
		//^ remove all now-redundant stored data from thread pool to minimise program's heap memory usage
		return result;
		//^ returns the result as an jagged int array
	}

	private static int[][] normalization(int[][] unformatted, int subArraysCount, int subArraysLength){
		int threadCount = Task4.threadPool.threadCount();
		//^ ask thread pool how many sub-threads is it currently handling
		int[][] matrix = new int[subArraysCount][subArraysLength];
		//^ creates new int[][] for the result with dimensions based on the original matrix
		int[][] preMatrix =  new int[threadCount][];
		//^ where the jagged int array 
		int totalSize = matrix.length * matrix[0].length;
		//^ get element count to calculate distributed workload size
		int sectorSize = subArraysLength;
		//^ better renaming for method;s body for easier code development and maintenance 
		int sectorCount = subArraysCount / threadCount;
		//^ calculate how many sub-arrays (of the jagged array) each thread can handle
		int sectorCountRemainder = subArraysCount % threadCount;
		//^ remainder from "sectorCount" calculation
		int distributedLoadLength;
		//^ stores the length (element count) distributed load
		int matrixIndex;
		//^ index of the to-be-returned result matrix 
		int activeThreads = threadCount;
		//^ better renaming for method's body for easier code development and maintenance 
		int[] args;
		
		distributedLoadLength = sectorCount * sectorSize;
		//^ Assume there is no remainder in the "sectorCount" calculation
		
		//: increase workload if the "distributedLoadLength" assumption was wrong
		if (sectorCountRemainder != 0) { 
			sectorCount++; 
			distributedLoadLength = sectorCount * sectorSize;
			activeThreads = (totalSize / distributedLoadLength)+1;
		}
		
		args = sliceIndexByWorkload(unformatted, 0, distributedLoadLength, false);
		if (threadCount == 1){ args[1] = 1; }
		//^ if only one sub-thread was used
		Task4.threadPool.enqueueJob( new Task4JobNormalization(Task4.serializeIntArrArr(Arrays.copyOfRange(unformatted,0,args[1])),args[2],distributedLoadLength) );
		//^ serialize queue the first job (the beginning)
		
		for (int index = 1; index < activeThreads; index++) {
			//* serialize queue the other jobs (to the end) 
			args = sliceIndexByWorkload(unformatted, index*distributedLoadLength, (index+1)*distributedLoadLength, false);
			//Task4.threadPool.enqueueJob( new Task4JobNormalization(Task4.serializeIntArrArr(unformatted),(index*distributedLoadLength),distributedLoadLength) );
			if (args[1] == 0) { args[1] = unformatted.length; }
			//^ for the last job
			Task4.threadPool.enqueueJob( new Task4JobNormalization(Task4.serializeIntArrArr(Arrays.copyOfRange(unformatted,args[0],args[1])),args[2],distributedLoadLength) );
		}
		
		//: wake up thread pool and get the sub-threads collective results
		threadPool.wakeUp();
		preMatrix = Task4.deserializeIntArrArr(threadPool.getResults());
		
		//: translate the result to the matrix due to the place-holderelements
		matrixIndex = 0;
		for (int preMatrixIndex = 0; preMatrixIndex < preMatrix.length; preMatrixIndex++) {
			boolean doneAllElements = false;
			for (int jobResultIndex = 0; jobResultIndex < preMatrix[preMatrixIndex].length; jobResultIndex += sectorSize ) {
				matrix[matrixIndex] = Arrays.copyOfRange( preMatrix[preMatrixIndex], jobResultIndex, jobResultIndex+sectorSize );
				//^ get all elements for one row of the resulting matrix
				matrixIndex++;
				//^ next row
				if ((matrixIndex*subArraysLength) >= totalSize) { doneAllElements = true; break; }
				//^ ignore the place-holders
			}
			if (doneAllElements) { break; }
		}
		
		threadPool.clear();
		//^ remove all now-redundant stored data from thread pool to minimise program's heap memory usage
		return matrix;
		//^ return as the kernel application result normalized
	}
	private static void poisonPill() {
		int threadCount = Task4.threadPool.threadCount();
		for (int index = 0; index < threadCount; index++) { 
			//* fills the thread pool with Poison Pills to close all threads
			Task4.threadPool.enqueueJob( new Task4JobPoisonPill() );
		}
		Task4.threadPool.wakeUp();
		//^ make thread pool send poison pill (as jobs) to the sub-theads to execute
	}
    private static byte[] serializeIntArrArr(int[][] intArrArr){
    	//* To send serialized copies so referencing between nodes are limited to twice per communication/message
        ByteArrayOutputStream byteOutStream = new ByteArrayOutputStream();
        //^ holds and formats the byte data of the argument
        ObjectOutputStream outStream = null;
        //^ 'ObjectOutputStream' serialize and write objects.
        //^ Initialized as null because of the try-statement but null should never used
        
        try {
        	//^ try-statement to deal with possible IOException errors (mandated by compiler)
	        outStream = new ObjectOutputStream(byteOutStream);
	        //^ 'ObjectOutputStream' initialized for serialization and writing to 'byteOutStream'
	        outStream.writeObject(intArrArr);
	        //^ serialize the argument and writes it to 'byteOutStream'
	        outStream.close();
	        //^ closes initialization to free up resources
        }
        catch (IOException e) {	e.printStackTrace(); }
        //^ for possible errors relating to serialization and the 'ObjectOutputStream' instance
        
        return byteOutStream.toByteArray();
        //^ Returns a byte array containing the serialized data
    }
    private static int[][] deserializeIntArrArr(byte[] data){
    	//* no 200ms network delay in this method's calls because 'main' and 
    	//* the thread pool are both in the same main thread
        ByteArrayInputStream byteInStream = new ByteArrayInputStream(data);
        //^ holds and formats the byte data of the argument
        ObjectInputStream inStream;
        //^ 'ObjectOutputStream' serialize and write objects.
        int[][] deserialized = null;
        //^ initialized as null because of the try-statement but null should never be returned
        
        try {
        	//^ try-statement to deal with potential IOException or ClassNotFoundException errors (mandated by compiler)
	        inStream = new ObjectInputStream(byteInStream);
	        // 'ObjectInputStream' initialized for deserialization and writing to 'byteInStream'
	        deserialized = (int[][]) inStream.readObject();
	        //^ deserialize the byte array argument and writes it to 'byteOutStream'.
	        //^ The only code in this method that can potentially cause a 'ClassNotFoundException' error.
	        inStream.close();
	        //^ closes initialization to free up resources
        }
        catch (IOException|ClassNotFoundException e) {	e.printStackTrace(); }
        //^ for possible errors relating to deserialization, int[][] parsing, and the 'ObjectInputStream' instance
        
        return deserialized;
        //^ Returns a 2d int array containing the deserialized data
    }
	private static int inputFailureRate(Scanner scanner) {
		//* private method of the main Task4 class.
		//* Code taken and modified from "Utilities.getProcessingEleCount()".
		//: set-up
		boolean validCount = false;
		//^ stores the validity of users input
		int userInput = 0;
		//^ '0' is a placeholder, but assume user first meant 0% failure rate
		
		while(!validCount) {
			//* gets a valid input (0-100 as percentage) from user
			System.out.println("Enter failure rate for sub-threads before they return results (in percentage between 0-100)");
			if (!scanner.hasNextInt()) {
				System.out.println("Error encounted on human counterpart: invalid input - input must be an integer");
				scanner.next();
				continue;
			}
			userInput = scanner.nextInt();
			if( userInput < 0) {
				//* below percentage range
				System.out.println("Error encounted on human counterpart: invalid input - (integer) input must be positive");
				scanner.next();
				continue;
			}
			if( userInput > 100) {
				//* above percentage range
				System.out.println("Error encounted on human counterpart: invalid input - connot be above 100%");
				scanner.next();
				continue;
			}
			//: success
			System.out.println("Human counterpart compliant");
			System.out.println( String.format("Failure rate is %d percent", userInput) );
			validCount = true; 
		}
		
		//: success
		//scanner.close();
		return userInput;
	}
}
