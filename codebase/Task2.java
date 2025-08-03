public class Task2 {
	public static int[][] matrixResult2Sharpen;
	//^ the result of deep-copying "matrixResult2"'s values 
	//^ before applying the edge-detection kernel filter.
	//^ The threads can read or write to this concurrently.
	public static boolean toFormat = false;
	//^ tells the threads if you apply kernel filter or
	//^ to deep-copy.
	public static int[][] matrixResult2;
	//^ for the threads to write to, for the matrix result 
	//^ of both kernels in the multi-threaded solution, concurrently.
	private static Task2WorkerThread[] threads;
	//^ set-up the thread pool to store the threads
	private static Utilities utilities = new Utilities();
	//^ for printing matrixes and generating matrixes
	
	public static void main(String[] args) {
		int[][] matrix = Task2.utilities.matrixGen();
		//^ generate the 10,000 by 10,000 random matrix
		utilities.printMatrix(matrix, "Randomly generated matrix:");
		//^ prints the initial matrix
		
		//: set up the atomic two-dimentional int array fields
		Task2.matrixResult2 = new int[matrix.length][matrix[0].length];
		Task2.matrixResult2Sharpen = new int[matrix.length][matrix[0].length];
		
		int[][] matrixResult = Task2.singleThreadedSolution(matrix, Task2.utilities);
		//^ doing the golden standard (with execution duration) for comparison with the multi-threaded solution
		
		//: threaded (task 2 solution)
		System.out.println("Program is now doing the threaded solution...");
		int threadCount = Task2.utilities.getProcessingEleCount();
		//^ get the processor count form user (must be in range of 0 to maximum available processors)
		long startTime = System.nanoTime();
		//^ start execution time
		Task2.multiThreadedSolution(matrix, threadCount);
		//^ applying one kernel filter after the other (sharpen then edge-detection) but with parallel threads
		Task2.utilities.executionTime(startTime);
		//^ prints execution time of applying the kernel filters
		utilities.printMatrix(Task2.matrixResult2, "multi threaded solution result:");
		//^ prints the resulting matrix
		System.out.println("...The threaded solution has finished");
		
		System.out.println(Task2.utilities.compareMatrixies(matrixResult, Task2.matrixResult2));
	}
	private static void multiThreadedSolution(int[][] matrix, int threadCount){
		//: set-up
		int totalSize = matrix.length * matrix[0].length;
		int sectorSize = totalSize / threadCount;
		//^ calculate element count for each job distribution 
		Task2.threads = new Task2WorkerThread[threadCount];
		//^ set-up the thread pool
		
		for (int index = 0; index < Task2.threads.length; index++) {
			Task2.threads[index] = new Task2WorkerThread();
			Task2.threads[index].start();
		}
		
		multiThreadedJob(1, matrix, threadCount, sectorSize, totalSize);
		//^ apply the sharpen kernel
		
		//: deep-copy the result to pass the values, instead of reference, to the next job 
		Task2.toFormat = true;
		multiThreadedJob(0, new int [][]{{}}, threadCount, sectorSize, totalSize);
		//^ values of first 2 arguments do not matter as they will not be used
		Task2.toFormat = false;
		
		multiThreadedJob(2, Task2.matrixResult2Sharpen, threadCount, sectorSize, totalSize);
		//^ apply the edge-detection kernel
		
		for (int index = 0; index < Task2.threads.length; index++) { Task2.threads[index].done(); }
		//^ acts like a Poison Pill
		for (int index = 0; index < Task2.threads.length; index++) { 
			try { Task2.threads[index].join(); } catch (InterruptedException e) { e.printStackTrace(); } 
		}
	}
	private static void multiThreadedJob(int kernelType, int[][] matrix, int threadCount, int sectorSize, int totalSize){
		
		Task2.threads[threadCount-1].setJob( new Task2Job(kernelType,matrix,(threadCount-1)*sectorSize,totalSize-1) );
		//^ fill the last thread's job of the thread pool first.
		//^ Last thread runs (with the job) with the sector size and leftover (which is equal or more  
		//^ than the rest), hence it runs before the others.
		//^ It occupies the last index because its sector size and leftover are at the end of the matrix instead of
		//^ the beginning.
		
		for (int index = 0; index < threadCount-1; index++) { 
			//* fills the rest of the thread pool and gives the data to the rest of the threads to do the jobs
			Task2.threads[index].setJob( new Task2Job(kernelType,matrix,index*sectorSize,((index+1)*sectorSize)-1) );
		}
		
		for (int index = 0; index < Task2.threads.length; index++) { 
			//* wait for all threads' jobs to finish
			while (!Task2.threads[index].isJobDone()) {  
				try { Thread.sleep(1); } catch (InterruptedException e) { }
				//^ to avoid busy-waiting
			}
		}
	}
	private static int[][] singleThreadedSolution(int[][] matrix, Utilities utilities)/*golden standard*/{
		GoldenStandard goldenStandard = new GoldenStandard();
		//^ instantiating the class that does the golden standard solution
		
		System.out.println("Program is now doing the golden standard solution...");
		long startTime = System.nanoTime();
		//^ start execution time
		int[][] matrixResult = goldenStandard.apply(matrix);
		//^ applying one kernel filter after the other (sharpen then edge-detection) 
		utilities.executionTime(startTime);
		//^ prints execution time of applying the kernel filters
		utilities.printMatrix(matrixResult, "golden standard solution result:");
		//^ prints the resulting matrix
		System.out.println("...The golden standard solution has finished");
		
		return matrixResult;
	}
}
