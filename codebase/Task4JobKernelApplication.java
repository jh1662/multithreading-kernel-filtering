//: imports
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;

public class Task4JobKernelApplication implements Task4Job {
	//: set-up.
	//: Kernels declared in this way to allow other developers to easily manipulate its elements' value
	//: and program will still work as intended.
	private int[][] kernelSharpen = { 
		//* element's values can be changed if wished by a developer
		{0, -1, 0},
		{-1, 5, -1}, 
		{0, -1, 0}
	};
	private int[][] kernelEdgeDetection = { 
		//* element's values can be changed if wished by a developer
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
	private int[] result;
	//^ where the result of the job is stored to be later fetched by the worker node/thread
 
	public Task4JobKernelApplication(int kernelType, byte[] matrixInput, int start, int end) {
		this.kernelType = kernelType;
		this.matrixInput = this.deserializeIntArrArr(matrixInput); 
		this.start = start;
		this.end = end;
	}
	@Override
	public boolean isDone()/*getter method*/{ return this.done; }
	@Override
	public int[] perform() {
		//: set-up
		int matrixElement;
		//^ where the result of applying kernel, on a element, is temporarily stored
		int loops = this.end - this.start;
		//^ tells the nested loop how many matrix elements to apply the operation on (is calculated)
		this.result = new int[loops+1];
		//^ field assignment is based on local variable, hence it is here instead of in the constructor
		boolean first = true;
		//: set up the starting coords of the matrix
		int yAxis = start / this.matrixInput[0].length;
		//^ the index of the array of int sub-arrays - calculated by "start" and matrix dimensions
		int xAxis = start % this.matrixInput[0].length;
		//^ the index of the selected sub-array - calculated by "start" and dimensions
		
		//: apply kernel to each of the matrix elements
		for (int y = yAxis; y < this.matrixInput.length; y++) {
			if (loops < 0)/* thread finish its part of the matrix*/{ break; }
			if(!first)/* in next sub-arrays, always start with index of 0*/{ xAxis = 0;}
			first = !first;
			//^ no longer the first applied sub-array
			
			for (int x = xAxis; x < this.matrixInput[0].length; x++) {
				loops--;
				//: applies kernel of element depending on which kernel is selected.
				//: Didn't use enumerations (enum) because it will make the serialization process, to
				//: prevent cross-node reference passes, more complex and takes more 
				//: computational time.
				switch(this.kernelType) {
				case 1: matrixElement = this.element(kernelSharpen, this.matrixInput, y, x); break;
				//^ '1' corresponds to applying the Sharpen kernel
				default: matrixElement = this.element(kernelEdgeDetection, this.matrixInput, y, x); break;
				//^ when kernelType == 2.
				//^ '2' corresponds to applying the Edge-Detection kernel.
				//^ using default satisfy compiler so I do not need to initialize 'matrixElement' with
				//^ a redundant value.
				}
				
				this.result[((result.length-1)-loops)-1] = matrixElement;
				//^ immediately write the new element value to the array of int arrays (concurrently)
				
				if (loops < 0){ break; }
				//^ if job has finished creating its part of the result	
			}
		}
		this.done = true;
		//^ job finished
		return this.result;
		//^ store result for worker thread to fetch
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
	@Override
    public int[][] deserializeIntArrArr(byte[] data){
		//^ has to be public because it is part of the 'Task3Job' interface
    	//* to deserialize the raw data int[][] to operate on it
        ByteArrayInputStream byteInStream = new ByteArrayInputStream(data);
        //^ holds and formats the byte data of the argument
        ObjectInputStream inStream; 
        //^ 'ObjectOutputStream' serialize and write objects.
        int[][] deserialized = null;
        //^ initialized as null because of the try-statement but null should never be returned
        
        try {
        	//^ try-statement to deal with potential IOException or ClassNotFoundException errors (mandated by compiler)
	        inStream = new ObjectInputStream(byteInStream);
	        //^ 'ObjectInputStream' initialized for deserialization and writing to 'byteInStream'
	        deserialized = (int[][]) inStream.readObject();
	        //^ deserialize the byte array argument and writes it to 'byteOutStream'.
	        //^ the only code in this method that can potentially cause a 'ClassNotFoundException' error.
	        inStream.close();
	        //^ closes initialization to free up resources
        }
        catch (IOException|ClassNotFoundException e) {	e.printStackTrace(); }
        //^ for possible errors relating to deserialization, int[][] parsing, and the 'ObjectInputStream' instance
        
        return deserialized;
        //^ Returns a 2d int array containing the deserialized data
    }
}