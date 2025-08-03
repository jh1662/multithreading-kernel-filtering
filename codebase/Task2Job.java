public class Task2Job{
	//: set-up.
	//: kernels declared in this way to allow other developers to easily manipulate its elements' value
	private int[][] kernelSharpen = { 
		{0, -1, 0},
		{-1, 5, -1}, 
		{0, -1, 0}
	};
	private int[][] kernelEdgeDetection = { 
		{-1, -1, -1},
		{-1, 8, -1},
		{-1, -1, -1}
	};
	
	private boolean done = false;
	//^ notify main thread when the job has finished
	private int kernelType;
	//^ determines which kernel filter (Sharpen or Edge-Detection) will be used
	private int[][] matrixInput;
	//^ the matrix to apply the specified kernel filter on
	private int start;
	//^ to calculate the position of the first matrix element to apply the operation on.
	private int end;
	//^ to calculate the position of the last matrix element to apply the operation on.
	private int loops;
	//^ tells the nested loop how many matrix elements to apply the operation on (is calculated)
	private int xAxis;
	//^ the index of the array of int sub-arrays - calculated by "start" and matrix dimensions
	private int yAxis;
	//^ the index of the selected sub-array - calculated by "start" and dimensions
	
	public Task2Job(int kernelType, int[][] matrixInput, int start, int end) {
		this.kernelType = kernelType;
		this.matrixInput = matrixInput; 
		this.start = start;
		this.end = end;
		this.loops = this.end - this.start;
		this.yAxis = start / Task2.matrixResult2.length;
		this.xAxis = start % Task2.matrixResult2.length;
	}
	public boolean isDone() { return this.done; }
	public void perform() {
		if(Task2.toFormat) { this.deepCopyMatrix(Task2.matrixResult2, Task2.matrixResult2Sharpen); return; }
		//: set-up
		int matrixElement;
		int loops = this.loops;
		boolean first = true;
		//: set up the starting coords of the matrix
		int yAxis = this.yAxis;
		int xAxis = this.xAxis;
		
		//: apply kernel to each of the matrix elements
		for (int y = yAxis; y < this.matrixInput.length; y++) {
			if (loops < 0)/* thread finish its part of the matrix*/{ break; }
			if(!first)/* in next sub-arrays, always start with index of 0*/{ xAxis = 0;}
			first = !first;
			
			for (int x = xAxis; x < this.matrixInput[0].length; x++) {
				loops--;
				switch(this.kernelType) {
				case 1: matrixElement = this.element(kernelSharpen, this.matrixInput, y, x); break;
				default: matrixElement = this.element(kernelEdgeDetection, this.matrixInput, y, x); break;
				//^ when kernelType == 2
				
				}
				
				Task2.matrixResult2[y][x] = matrixElement;
				//^ immediately write the new element value to the array of int arrays (concurrently)
				
				if (loops < 0){ break; }
				//^ if job has finished creating its part of the result	
			}
			
		}
		
		this.done = true;
		//^ job finished
	}
	private int element(int[][] kernel, int[][] matrixInput, int yAxis, int xAxis) {
		int total = 0;
		//^ set-up
		//: apply kernel to the element with the element's neighbors
		for (int yAxisKernel = -1; yAxisKernel < kernel.length-1; yAxisKernel++) {
			for (int xAxisKernel = -1; xAxisKernel < kernel.length-1; xAxisKernel++) {
				try { total += kernel[yAxisKernel+1][xAxisKernel+1] * matrixInput[yAxis+yAxisKernel][xAxis+xAxisKernel]; }
				catch(ArrayIndexOutOfBoundsException error) { }
				//^ works as zero-padding by not adding operations that include out-of-bounds
				//^ indexes as that will be that same as adding zero.
			}
		}
		return total;
	}
	private void deepCopyMatrix(int[][] matrixCopy, int[][] matrixPaste){
		//* to prevent the reference passed instead of the values (deep-copy)
		//:set-up
		int loops = this.loops;
		boolean first = true;
		//: set up the starting coords of the matrix
		int yAxis = this.yAxis;
		int xAxis = this.xAxis;
		
		//: deep-copy each of the matrix elements within specified range
		for (int y = yAxis; y < matrixCopy.length; y++) {
			if (loops < 0)/* thread finish its part of the matrix*/{ break; }
			if(!first)/* in next sub-arrays, always start with index of 0*/{ xAxis = 0;}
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
}
