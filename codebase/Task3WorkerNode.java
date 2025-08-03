//: import for serialization.
//: As compute nodes have copies of the built-in libraries, this is not shared
//: memory - sticking to the Thread-per-Node model (HPC cluster simulation).
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class Task3WorkerNode extends Thread {
	//* simulates an individual compute node in a HPC cluster in accordance to
	//* the Thread-per-Node model.
	private Task3Job job;
	//^ stores the current job
	private boolean jobDone = true;
	//^ toggles when either a new job is given or the current job has finished
	private boolean running;
	//^ acts as a Poison Pill
	private int[] jobResult;
	//^ result of current job is caught and stored here
	
	public void setJob(byte[] job) { 
		//^ called by main thread when a new job needs doing
		this.job = this.deserializeJob(job);
		this.jobDone = false;
	}
	public void done()/*setter method*/{ this.running = false;	}
	//^ when thread is no longer needed - gets called by main thread
	public boolean isJobDone()/*getter method*/{ return this.jobDone; }
	//^ when thread finished current job - gets called by main thread
	public byte[] requestResult() { return this.serializeIntArr(this.jobResult); }
	//^ in compute clusters, results are stored in the worker nodes before retrieval
	public void clear() { this.jobResult = null; }
	//^ to help prevent the Java program from exceeding the default maximum heap size limit
	
	public void run() {
		this.running = true;
		//^ dictates if the thread should continue running or end
		while (this.running) {
			//* while-loop runs constantly till thread must end 
			if (job != null && !this.jobDone) {
				//^ execute when there is an existing job that is not completed
				jobResult = this.job.perform();
				//^ where the job actually gets done
				if (jobResult.length == 0 ) { this.running = false; }
				//^ shuts down thread (after this loop) if job is a Poison Pill
				this.jobDone = true;
				//^ prevents node from repeating the same job twice (clears redundancy)
				this.job = null;
				//^ prevents node from running empty code before first job
			}
			try { Thread.sleep(1); } catch (InterruptedException e) { }
			//^ to avoid busy-waiting
		}
	}
    private byte[] serializeIntArr(int[] array){
    	//* to send the result as a serialized raw data message instead of pass by reference
        ByteArrayOutputStream byteOutStream = new ByteArrayOutputStream();
        //^ holds and formats the byte data of the argument
        ObjectOutputStream outStream = null;
        //^ 'ObjectOutputStream' serialize and write objects.
        //^ initialized as null because of the try-statement but null should never used
        
        try {
        	//^ try-statement to deal with possible IOException errors (mandated by compiler)
	        outStream = new ObjectOutputStream(byteOutStream);
	        //^ 'ObjectOutputStream' initialized for serialization and writing to 'byteOutStream'
	        outStream.writeObject(array);
	        //^ serialize the argument and writes it to 'byteOutStream'
	        outStream.close();
	        //^ closes initialization to free up resources
        }
        catch (IOException e) {	e.printStackTrace(); }
        //^ for possible errors relating to serialization and the 'ObjectOutputStream' instance
        return byteOutStream.toByteArray();
        //^ Returns a byte array containing the serialized data
    }
    private Task3Job deserializeJob(byte[] data){
    	//* to deserialized the raw data message into a job
        ByteArrayInputStream byteInStream = new ByteArrayInputStream(data);
        //^ holds and formats the byte data of the argument
        ObjectInputStream inStream; 
        //^ 'ObjectOutputStream' serialize and write objects.
        Task3Job deserialized = null;
        //^ initialized as null because of the try-statement but null should never be returned
        
        try {
        	//^ try-statement to deal with potential IOException or ClassNotFoundException errors (mandated by compiler)
	        inStream = new ObjectInputStream(byteInStream);
	        //^ 'ObjectInputStream' initialized for deserialization and writing to 'byteInStream'
	        deserialized = (Task3Job) inStream.readObject();
	        //^ deserialize the byte array argument and writes it to 'byteOutStream'.
	        //^ the only code in this method that can potentially cause a 'ClassNotFoundException' error.
	        inStream.close();
	        //^ closes initialization to free up resources
        }
        catch (IOException|ClassNotFoundException e) {	e.printStackTrace(); }
        //^ for possible errors relating to deserialization, job parsing, and the 'ObjectInputStream' instance
        return deserialized;
        //^ Returns a job containing the deserialized data  
    }
}
