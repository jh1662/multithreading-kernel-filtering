package redundant;
//System.out.println(kernelType+" - start end "+start+" , "+end);
/* //^ Other developers can easily change matrix size as long as its not below 1x1. */
/* worse version of 0-padding:
				if(yAxis == 0) {
					if (xAxis == 0) {
						matrixPart = new int[][]{ 
							{0, 0, 0}, 
							{0, matrixInput[yAxis][xAxis], matrixInput[yAxis][xAxis+1]}, 
							{0, matrixInput[yAxis+1][xAxis], matrixInput[yAxis+1][xAxis+1]}
						};
					}
					else if ( (-1 < xAxis) && (xAxis < matrixInput[0].length-1) ) {
						 matrixPart = new int[][]{ 
							{0, 0, 0}, 
							{matrixInput[yAxis][xAxis-1], matrixInput[yAxis][xAxis], matrixInput[yAxis][xAxis+1]}, 
							{matrixInput[yAxis+1][xAxis-1], matrixInput[yAxis+1][xAxis], matrixInput[yAxis+1][xAxis+1]}
						};
					}
					else {
						 matrixPart = new int[][]{ 
								{0, 0, 0}, 
								{matrixInput[yAxis][xAxis-1], matrixInput[yAxis][xAxis], 0}, 
								{matrixInput[yAxis+1][xAxis-1], matrixInput[yAxis+1][xAxis], 0}
						};
					}
				}
				else if( yAxis == matrixInput.length-1 ) {
					if (xAxis == 0) {
						matrixPart = new int[][]{ 
								{0, matrixInput[yAxis-1][xAxis], matrixInput[yAxis-1][xAxis+1]}, 
								{0, matrixInput[yAxis][xAxis], matrixInput[yAxis][xAxis+1]}, 
								{0, 0, 0}
						};
					}
					else if ( (0 < xAxis) && (xAxis < matrixInput[0].length-1) ) {
						matrixPart = new int[][]{ 
								{matrixInput[yAxis-1][xAxis-1], matrixInput[yAxis-1][xAxis], 0}, 
								{matrixInput[yAxis-1][xAxis], matrixInput[yAxis][xAxis], 0}, 
								{0, 0, 0}
						};
					}
					else {
						matrixPart = new int[][]{ 
								{matrixInput[yAxis-1][xAxis-1], matrixInput[yAxis-1][xAxis],0}, 
								{matrixInput[yAxis-1][xAxis], matrixInput[yAxis][xAxis], 0}, 
								{0, 0, 0}
						};
					}
				}
				else {
					if (xAxis == 0) {
						matrixPart = new int[][]{ 
								{0, matrixInput[yAxis-1][xAxis], matrixInput[yAxis-1][xAxis+1]}, 
								{0, matrixInput[yAxis][xAxis], matrixInput[yAxis][xAxis+1]}, 
								{0, matrixInput[yAxis+1][xAxis], matrixInput[yAxis+1][xAxis+1]}
						};
					}
					else if ( xAxis == matrixInput[0].length-1 ) {
						matrixPart = new int[][]{ 
								{matrixInput[yAxis-1][xAxis-1], matrixInput[yAxis-1][xAxis], 0}, 
								{matrixInput[yAxis][xAxis-1], matrixInput[yAxis][xAxis], 0}, 
								{matrixInput[yAxis+1][xAxis-1], matrixInput[yAxis+1][xAxis], 0}
						};
					}
					else {
						matrixPart = new int[][]{ 
								{matrixInput[yAxis-1][xAxis-1], matrixInput[yAxis-1][xAxis], matrixInput[yAxis-1][xAxis+1]}, 
								{matrixInput[yAxis][xAxis-1], matrixInput[yAxis][xAxis], matrixInput[yAxis][xAxis+1]}, 
								{matrixInput[yAxis+1][xAxis-1], matrixInput[yAxis+1][xAxis], matrixInput[yAxis+1][xAxis+1]}
						};
					}
				}
				
				
				switch(kernelType) {
				case 0: matrixResult[yAxis][xAxis] = element(this.kernelSharpen, matrixPart); break;
				default: matrixResult[yAxis][xAxis] = element(this.kernelEdgeDetection, matrixPart);
				}
			}
		}
*/
/* check instead of subtraction:
	private int sameMatrixes(int[][] matrix1, int[][] matrix2) {
		//* 0 means same
		//* 1 or 2 means not same
		if ( (matrix1.length != matrix2.length) || (matrix1[0].length != matrix2[0].length) ) { return 1; }
		for (int yAxis = 0; yAxis < matrix1.length; yAxis++) {
			for (int xAxis = 0; xAxis < matrix1.length; xAxis++) {
				if (matrix1[yAxis][xAxis] != matrix2[yAxis][xAxis]) { return 2; }
			}
		}
		return 0;
	}
*/
/*
import java.util.concurrent.atomic.AtomicIntegerArray;

public class AtomicInt2DArray {
	private AtomicIntegerArray[] atomicMatrix;
	
	public AtomicInt2DArray(int[][] matrix) {
		atomicMatrix = new AtomicIntegerArray[matrix.length];
		for (int index = 0; index < matrix.length; index++) {
			AtomicIntegerArray[] row = {}
			atomicMatrix[index] = new AtomicIntegerArray[matrix[index].length] ;
		}
	}
}

*/
/*
for (int i = 0; i < numberOfThreads; i++) {
    try {
        workerThreads[i].join();
    } catch (InterruptedException e) {
        e.printStackTrace();
    }
}
*/
//int leftoverSize = ( matrix.length * matrix[0].length ) / threadCount;
////^ calculate leftover element count
/*
	private int[][] fill2Dwith1Ds(int[][] matrix, int[] elements, int start) {
		//: set-up
		int yAxis = start / matrix.length;
		int xAxis = start % matrix.length;
		
		for (int index = 0; index < elements.length; index++) {
			matrix[yAxis][xAxis] = elements[index];
			xAxis++;
			if( xAxis == matrix[0].length ) {
				yAxis++;
				xAxis = 0;
			}
		}
		return matrix;
	}

	private void update(int start, int[] elements) {
		//: set-up
		int yAxis = start / Task2.matrixResult2.length;
		int xAxis = start % Task2.matrixResult2.length;
		
		for (int index = 0; index < elements.length; index++) {
			Task2.matrixResult2[yAxis].set(xAxis,elements[index]);
			xAxis++;
			if( xAxis == Task2.matrixResult2[0].length() ) {
				yAxis++;
				xAxis = 0;
			}
		}
	}
*/
/*
long startTime = System.nanoTime();
System.out.println(kernelType+" - thread's set up and processing"); utilities.executionTime(startTime);
*/
/*
 * import java.util.concurrent.atomic.AtomicIntegerArray;
		//: set-up the array of atomic int arrays
		Task2.matrixResult2Atomic = new AtomicIntegerArray[matrix.length];
		for (int index = 0; index < matrix.length; index++) { 
			Task2.matrixResult2Atomic[index] = new AtomicIntegerArray(new int[matrix[0].length]);
		}
 */
/*
private void atomic2dToInt2dPart() {
	//: set-up
	int loops = this.loops;
	boolean first = true;
	
	//: set up the starting coords of the matrix
	int yAxis = this.yAxis;
	int xAxis = this.xAxis;
	
	//: format one element at a time
	for (int y = yAxis; y < this.matrixInput.length; y++) {
		if (loops < 0) thread finish its part of the matrix{ break; }
		if(!first) in next sub-arrays, always start with index of 0{ xAxis = 0;}
		first = !first;
		
		for (int x = xAxis; x < this.matrixInput[0].length; x++) {
			loops--;
			Task2.matrixResult2[y][x]=Task2.matrixResult2Initial[y].get(x);
			//^ immediately write the new element value to the array of atomic int arrays (concurrently)
			}
			
			if (loops < 0){ break; }
			//^ if job has finished creating its part of the result	
		
		
	}
}
*/
//public static int[][] matrixResult2Initial;
////^ for the threads to read and write to for data
/*
private void deepCopyMatrix(int[][] matrixCopy, int[][] matrixPaste){
	//* to prevent the reference passed instead of the values (deep-copy)
	//:set-up
	int loops = this.loops;
	boolean first = true;
	//: set up the starting coords of the matrix
	int yAxis = this.yAxis;
	int xAxis = this.xAxis;
	
	//: apply kernel to each of the matrix elements
	for (int y = yAxis; y < matrixCopy.length; y++) {
		if (loops < 0) thread finish its part of the matrix{ break; }
		if(!first) in next sub-arrays, always start with index of 0{ xAxis = 0;}
		first = !first;
		
		for (int x = xAxis; x < matrixCopy[0].length; x++) {
			loops--;
			matrixPaste[y][x] = matrixCopy[y][x];
			//^ DEEP-copy the element's value to the array of atomic int arrays (concurrently)
			
			if (loops < 0){ break; }
			//^ if job has finished creating its part of the result	
		}
	}
	this.done = true;
}
*/

/*
private static int[][] deepCopy(int[][] unformatted, int subArraysCount){
	int totalSize = matrix.length * matrix[0].length;
	int sectorSize = totalSize / subArraysCount;
	
	Task3.threadPool.enqueueJob( new Task3JobDeepCopy(unformatted,0,Task3.matrix[0].length) );
	
	for (int index = 1; index < subArraysCount; index++) { 
		//* fills the rest of the thread pool and gives the data to the rest of the threads to do the jobs
		Task3.threadPool.enqueueJob( new Task3JobDeepCopy(unformatted,(index*sectorSize)-1,Task3.matrix[0].length) );
	}
	
	Task3.threadPool.wakeUp();
	
	return Task3.threadPool.getResults();
}
*/
/*
for (int index = 0; index < this.threads.length; index++) {
	while (!threads[index].isJobDone()) {
		try { Thread.sleep(200); } catch (InterruptedException e) { e.printStackTrace(); }
		//^ to impose a delay of 200ms for each computational job executed to simulate the
		//^ speeds of modern computers and cluster networks.
		//^ this node-to-node message is to check if the current sub-thread has finished
		//^ the given job.
		try { Thread.sleep(1); } catch (InterruptedException e) { e.printStackTrace(); }
		//^ to avoid busy-waiting
	}

	int[] jobResult = this.deserializeIntArr(this.threads[index].requestResult());
	threadJobResults[index] = jobResult;
}
this.sleep = true;
*/