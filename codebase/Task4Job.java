import java.io.Serializable;
//^ For 'Task4Job' to implement 'Serializable'

public interface Task4Job extends Serializable{
	//^ any class implementing this interface also implements 'Serializable' so the classes'
	//^ instances are able to get serialized and deserialized.
	//* Interface allows the worker thread to accept any kind of job (deep copy and kernel application).
	//* Implemented by the 'Task4JobKernelApplication', 'Task4JobNormalization', and 
	//* 'Task4JobPoisonPill' classes.
	boolean isDone();
	//^ allows sub-thread to check if the job has finished yet (returns true if '.perform()' finishes)
	int[] perform();
	//^ Executes the main body (in the 'perform' public method) of the job in the sub-thread in
	//^ concurrency.
	int[][] deserializeIntArrArr(byte[] data);
	//^ Deserialises the 2d int array.
	//^ Due to the argument being serialized, reference calls are encapsulated inside of the
	//^ the method itself meaning that no "pass by reference" is done over the threads/nodes
	//^ in the computer network in the method's body.
	//^ Despite byte[] being an object, in a network simulation (Thread-per-Node model), 
	//^ byte[] serves container for raw data for Messaging Passing Interface (MPI), rather 
	//^ than a reference to the original data structure - thus the method call also does
	//^ not pass any direct reference calls between threads.
}

