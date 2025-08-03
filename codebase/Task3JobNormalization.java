//: relevant imports
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;

public class Task3JobNormalization implements Task3Job{
	private boolean done = false;
	//^ notify main thread when the job has finished
	private int[][] unformatted;
	//^ the matrix to apply the specified kernel filter on
	private int start;
	//^ to calculate the position of the first matrix element to apply the operation on.
	private int length;
	//^ tells the nested loop how many matrix elements to apply the operation on (is calculated)
	private int[] result;
	//^ where the result of the job is stored to be later fetched by the worker node/thread
	
	public Task3JobNormalization(byte[] unformatted, int start, int length) {
		this.unformatted = this.deserializeIntArrArr(unformatted);
		//^ originally serialized it to prevent passing of references between threads/nodes
		this.start = start;
		this.length = length;
		this.result = new int[length];
		//^ the result is based of how big of proportion of normalization we want this job
		//^ to do itself.
	}
	
	@Override
	public boolean isDone()/*getter method*/{ return this.done; }
	
	@Override
	public int[] perform(){
		//* to prevent the reference passed instead of the values (deep-copy)
		//:set-up
		boolean first = true;
		//^ for the stating index of the 2nd subject array and beyond
		int remaining = this.start;
		//: set up the starting index of the input (not all sub-arrays are always equal lengths)
		int yAxis = 0;
		//^ the starting index of the array of int sub-arrays - calculated by "start" and dimensions.
		//^ Assigned as zero for sake of initialization but the zero will not be read until change.
		int xAxis;
		//^ the starting index of the selected int sub-array - calculated by "start" and dimensions
		//^ (2nd dimensional index).
		int loops = this.length;
		//^ dictates how many elements left the job must operate on for its part of the normalization 
		
		//: calculate the index of the int array of int arrays (yAxis)
		for(int index = 0; index < this.unformatted.length; index++) {
			if (remaining <= this.unformatted[index].length-1) { yAxis = index; break; }
			remaining -= (this.unformatted[index].length);
		}
		
		xAxis = remaining;
		//^ 2nd dimension index is based on 1st dimension (yAxis) calculation
		
		//: normalize part of the kernel's result based within specified range
		for (int y = yAxis; y < this.unformatted.length; y++) {
			if (loops == 0)/* thread finish its part of the matrix*/{ break; }
			if(!first)/* in next sub-arrays, always start with index of 0*/{ xAxis = 0;}
			if (first) { first = false; };
			//^ after this iteration, the current iteration no longer be the first
			
			for (int x = xAxis; x < this.unformatted[y].length; x++) {
				//^ going via each element in current sub-array
				loops--;
				//^ one less element to process the current job's part of the normalization
				if (!( y == this.unformatted.length || x == this.unformatted[y].length )) {
					//^ prevent out-of-bounds error when going though the jagged array (as sub-array 
					//^ lengths are inconsistent and unknown).
					this.result[(this.result.length-1)-loops] = this.unformatted[y][x];
					//^ deep-copy the element's value to the array of atomic int arrays (concurrently)
				}
				else {
					this.result[(this.result.length-1)-loops] = 0;
					//^ We don't want resulting int[][] to also be jagged so we add placeholders as '0's
				}
				if (loops == 0){ break; }
				//^ if job has finished creating its part of the result	
			}
		}

		this.done = true;
		//^ to tell the corresponding worker thread that the job has finished when it checks it
		return this.result;
		//^ stores result for the corresponding worker thread to fetch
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
