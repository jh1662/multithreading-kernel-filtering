//: all relevant imports
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

public class Task4ThreadPool {
	//* thread pool is used to a Thread-per-Node model (HPC cluster of computer nodes).
	
	private boolean sleep;
	//^ stops the thread pool from searching for threads to 
	//^ message the jobs to when there are no jobs left.
	private Task4WorkerNode[] threads;
	//^ where the worker threads are referenced.
	//^ Each thread ID will be their index in the array
	private ArrayList<Task4Job> jobQueue;
	//^ FIFO stack structure (first in first out).
	//^ Contains the jobs as messages.
	private int[][] threadJobResults;
	//^ job results that are concurrently written to by the threads (atomic).
	//^ Each thread is to write to corresponding element, even if overwriting,
	//^ thus the index serves as the thread's ID (identification).
	private int maxJobs;
	//^ For code integrity purposes - if another developer changes initial 
	//^ matrix size to a small size it will still work (STILL MUST BE ATLEAST 1x1).
	private int failureRate;
	//^ Store the failure chance (in %) of a node failure to reflect possible node 
	//^ failure in the node cluster of the Thread-Per-Node model
	private Task4Job[] jobHistory;
	//^ store copies of every job, until clearance, because of the assumption that
	//^ at least one node will fail. 
	private int[] nodeInactivityCount;
	//^ time how many times the predicted completion duration has each node has run
	//^ the current node for.
	private int predictedCompletion;
	//^ predicted completion duration for the both kernel application and 
	//^ normalizations separately (total divided by 4).
	
	public Task4ThreadPool(int threadCount, int failureRate) {
		//: set-up the fields
		this.sleep = false;
		//^ activate the thread pool
		this.jobQueue = new ArrayList<Task4Job>();
		//^ for good practice and scalability - the data structure has dynamic size
		this.threadJobResults = new int[threadCount][];
		//^ is a jagged array, because jobs' returned int arrays' length are not predefined 
		this.failureRate = failureRate;
		//^ stored because we assume at least one sub-thread will fail
		this.predictedCompletion = (((3*threadCount)+9)/4)*1000;
		//^ prediction time of a quarter of "y=3x+9" (for each set of jobs) but in milliseconds
		//: set-up and fill the thread pool
		this.threads = new Task4WorkerNode[threadCount];
		for (int index = 0; index < threadCount; index++) {
			this.threads[index] = new Task4WorkerNode(failureRate, index);
			//^ worker thread instance, parameters are both primitives so no references
			//^ are passed cross-node/thread.
			this.threads[index].start();
			//^ start the thread's execution
		}
	}
	
	//: public methods that are called by main ('Task4') class
	public int threadCount() /*getter method*/ { return this.threads.length; }
	public void wakeUp() { this.start(); }
	//^ notifies the thread pool - simulates the ".notify()" method call 
	public void enqueueJob(Task4Job job) /*add method (FIFO style)*/ { jobQueue.add(job); }
	//^ enqueues a job by appending it to the end of the stack
	public byte[] getResults() /*getter method*/ { return this.serializeIntArrArr(this.threadJobResults); }
	public void clear() /*reset method*/ { 
		//* not exactly aligned with the Thread-per-Node Model but the program must not exceed the Java 
		//* default maximum heap memory limit, which cannot be changed in-program.
		//* The lower it is, the better the program's scalability.
		//: these data are, at this point of time, redundant so they must be deleted
		this.threadJobResults = new int[this.threads.length][]; 
		this.jobHistory = null;
		for (int index = 0; index < this.threads.length; index++) {	threads[index].clear();	}
		//^ clears each worker node's stored result
		try { Thread.sleep(200); } catch (InterruptedException e) { e.printStackTrace(); }
		//^ to impose a delay of 200ms to simulate the speeds of modern computers and cluster networks.
		//^ Tells all threads to delete their now redundant stored result.
	}
	
	private Task4Job dequeueJob() {
		//* follows the FIFO standard
		//: "First Out"
		Task4Job job = jobQueue.get(0);
		jobQueue.remove(0);
		return job;
		//^ to be sent, as a message, to the thread.
	}
	
	private void requestResults() {
		this.nodeInactivityCount = new int[this.threads.length];
		boolean allResults = false;
		//^ dictates if it thread pool should keep waiting for all results or not
		boolean[] alldone = new boolean[this.maxJobs];
		//^ only fetch results from the relevant threads to save processing time 
		while (!allResults) {
			//* far faster than the alternative of constantly checking a sub-thread job until it
			//* is done one at a time.
			for (int index = 0; index < this.maxJobs; index++) {
				//* get all results to if each thread has finished the job or not
				alldone[index] = threads[index].isJobDone();
				//^ store the each job status
			}
			try { Thread.sleep(200); } catch (InterruptedException e) { e.printStackTrace(); }
			//^ to impose a delay of 200ms for each computational job executed to simulate the
			//^ speeds of modern computers and cluster networks.
			//^ These node-to-node messages are to check if the all sub-thread has finished
			//^ their given jobs.
			allResults = true;
			//^ Assume that all threads have finished
			for (int index = 0; index < this.maxJobs; index++) {
				//* only gathers threads that were given relevant jobs
				if(alldone[index] == false) { 
					//^ current thread hasn't finished?
					allResults = false;
					//^ if one thread isn't finished then all threads are not finished!
					
					//: check for dead threads by multiple periodic calls.
					//: Assume that the main thread never dies.
					nodeInactivityCount[index]++;
					//^ sub-thread has not given result yet
					if (nodeInactivityCount[index]*200 > this.predictedCompletion) {
						//^ comparison is milliseconds.
						//^ Allow sub-thread to take up to double predicted duration to takes
						//^ int division and older/slower computers that run this program into account.
						//* If sub-thread takes too long, assume it died, then recreate it with the missing work.
						this.threads[index] = null;
						this.threads[index] = new Task4WorkerNode(failureRate, index);
						//^ make new thread in the dead thread's place in the thread pool
						this.threads[index].setJob(this.serializeJob(this.jobHistory[index]));
						//^ assign missing work based on job assignment history
						try { Thread.sleep(200); } catch (InterruptedException e) { e.printStackTrace(); }
						//^ to impose a delay of 200ms for another computational job executed to simulate the
						//^ speeds of modern computers and cluster networks.
						//^ Sent to the node in place of the one that was detected as dead.
						System.out.println(String.format("Thread pool detected dead node - node recreated and starting with former node's job (thread pool index: %d)", index));
						this.threads[index].start();
						//^ Tell the new sub-thread to start executing jobs.
						try { Thread.sleep(200); } catch (InterruptedException e) { e.printStackTrace(); }
						//^ to impose a delay of 200ms when telling the node to execute the job.
						//^ To simulate the speeds of modern computers and cluster networks.
						nodeInactivityCount[index] = 0;
						//^ reset inactivity counter as thread is brand new
					}
					
				}
			}
		}
		for (int index = 0; index < this.maxJobs; index++) {
			//* gather results of all relevant threads
			threadJobResults[index] = this.deserializeIntArr(this.threads[index].requestResult());
			//^ deserialize raw data MPI message into the fetched int[] result to be stored
		}
		try { Thread.sleep(200); } catch (InterruptedException e) { e.printStackTrace(); }
		//^ to impose a delay of 200ms for each computational job executed to simulate the
		//^ speeds of modern computers and cluster networks.
		//^ These node-to-node messages are to get the serialized results from the sub-threads.
	}
	private void start() {
		//* called by ".wakeUp()" by other classes.
		//* Assign jobs and gather results.
		this.maxJobs = jobQueue.size();
		jobHistory = jobQueue.toArray(new Task4Job[this.maxJobs]);
		this.sleep = false;
		while (!this.sleep) {
			try { Thread.sleep(1); } catch (InterruptedException e) { e.printStackTrace(); }
			//^ to avoid busy-waiting
			for (int index = 0; index < this.maxJobs; index++) {
				//* assign a job per worker thread 
				if (this.jobQueue.size() == 0) { break; }
				//^ cannot assign a non-existant job to a worker thread
				threads[index].setJob(this.serializeJob(this.dequeueJob()));
				//^ take from FIFO stack and into a serialized MPI message to the worker thread
			}
			try { Thread.sleep(200); } catch (InterruptedException e) { e.printStackTrace(); }
			//^ to impose a delay of 200ms for each computational job executed to simulate the
			//^ speeds of modern computers and cluster networks.
			//^ this node-to-node message is the serialized job from the main thread to the sub-thread.
			//^ Thread-pool can send multiple messages without waiting for delay of the sub-thread 
			//^ receiving the message.
			if (this.jobQueue.size() == 0) { this.sleep = true; }
			//^ go to sleep when there are currently no more jobs 
		}
		this.requestResults();
		//^ after assigning jobs, we gather all results when all threads finish their given jobs
	}
    private byte[] serializeJob(Task4Job job){
    	//* between thread pool and worker nodes/threads - to reduce reference calls as much as possible.
    	//* To send serialized copies so referencing between nodes are limited to twice per communication/message.
        ByteArrayOutputStream byteOutStream = new ByteArrayOutputStream();
        //^ holds and formats the byte data of the argument
        ObjectOutputStream outStream = null;
        //^ 'ObjectOutputStream' serialize and write objects.
        //^ initialized as null because of the try-statement but null should never used
        
        try {
        	//^ try-statement to deal with possible IOException errors (mandated by compiler)
	        outStream = new ObjectOutputStream(byteOutStream);
	        //^ 'ObjectOutputStream' initialized for serialization and writing to 'byteOutStream'
	        outStream.writeObject(job);
	        //^ serialize the argument and writes it to 'byteOutStream'
	        outStream.close();
	        //^ closes initialization to free up resources
        }
        catch (IOException e) {	e.printStackTrace(); }
        //^ for possible errors relating to serialization and the 'ObjectOutputStream' instance
        
        return byteOutStream.toByteArray();
        //^ Returns a byte array containing the serialized data
    }
    private int[] deserializeIntArr(byte[] data){
        ByteArrayInputStream byteInStream = new ByteArrayInputStream(data);
        //^ holds and formats the byte data of the argument.
        ObjectInputStream inStream;
        //^ 'ObjectOutputStream' serialize and write objects.
        int[] deserialized = null;
        //^ initialized as null because of the try-statement but null should never be returned
        
        try {
        	//^ try-statement to deal with potential IOException or ClassNotFoundException errors (mandated by compiler)
	        inStream = new ObjectInputStream(byteInStream);
	        //^ 'ObjectInputStream' initialized for deserialization and writing to 'byteInStream'
	        deserialized = (int[]) inStream.readObject();
	        //^ deserialize the byte array argument and writes it to 'byteOutStream'.
	        //^ the only code in this method that can potentially cause a 'ClassNotFoundException' error.
	        inStream.close();
	        //^ closes initialization to free up resources
        }
        catch (IOException|ClassNotFoundException e) {	e.printStackTrace(); }
        //^ for possible errors relating to deserialization, int[] parsing, and the 'ObjectInputStream' instance
        
        return deserialized;
        //^ Returns a int array containing the deserialized data
    }
    private byte[] serializeIntArrArr(int[][] array){
    	//* between thread pool and main - same thread but still used for deep-copying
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
	        //^ serialize the 2d int argument and writes it to 'byteOutStream'
	        outStream.close();
	        //^ closes initialization to free up resources
        }
        catch (IOException e) {	e.printStackTrace(); }
        //^ for possible errors relating to serialization and the 'ObjectOutputStream' instance
        
        return byteOutStream.toByteArray();
        //^ Returns a byte array containing the serialized data
    }
}
