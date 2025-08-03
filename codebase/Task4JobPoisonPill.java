
public class Task4JobPoisonPill implements Task4Job{
	//^ implements 'Task4Job' so it can be stored in the thread pool's 
	//^ FIFO job queue.
	private boolean done = false;
	//^ simple set-up

	@Override
	public boolean isDone() { return done; }
	//^ returns true when '.perform()' gets executed, otherwise return false
	
	@Override
	public int[] perform() { this.done = true; return new int[] { }; }
	//^ when sub-thread catches result of job, it breaks while-loop and
	//^ closes thread if result is an empty int array.
	//^ It returns int[] as the other jobs returns int[] as well, hence
	//^ why so does the method in the 'Task4Job' interface.

	@Override
	public int[][] deserializeIntArrArr(byte[] data) { return null;	}
	//^ this method will never be called but is there because deserialization
	//^ is one of the main parts of a job (hence is in the job interface),  
	//^ deserialized data to produce results, the Poison Pill enters sub-thread
	//^ but unlike jobs to process as a job to stop the sub-thread's while-loop 
	//^ (inside 'start' method) to close the sub-threads otherwise program will 
	//^ have zombie threads.
}

