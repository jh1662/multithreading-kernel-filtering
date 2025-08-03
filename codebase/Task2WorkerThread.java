public class Task2WorkerThread extends Thread{
	private Task2Job job;
	private boolean jobDone;
	private boolean running;
	
	public void setJob(Task2Job job) { 
		//^ called by main thread when a new job needs doing
		this.job = job;
		this.jobDone = false;
	}
	public void done() { this.running = false;	}
	//^ when thread is no longer needed - gets called by main thread
	public boolean isJobDone() { return this.jobDone; }
	//^ when thread finished current job - gets called by main thread
	public void run() {
		this.running = true;
		while (this.running) {
			if (job != null && !job.isDone()) {
				//^ execute when there is an existing job that is not completed
				this.job.perform();
				//^ where the job actually gets done
				this.jobDone = true;
				this.job = null;
			}
			try { Thread.sleep(1); } catch (InterruptedException e) { }
			//^ to avoid busy-waiting
		}
	}
}

