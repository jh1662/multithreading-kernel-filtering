/* links:
 * https://en.wikipedia.org/wiki/Kernel_(image_processing)
 */

/* For thread safety:
 * vars - private (encapsulation), setters and getters, log changes
 * threads - check log changes before operation
 * sync methods - double-edge sword e.g: too many threads that they are all slow
 * concurrent data types - maps and queues <-- might help or slow down

 * Tokens - access tokens passed around
 * latch - conditions needed for function execution by thread
 * barrier - combination of tokens and latches
 * semaphore -  like a thread pool but for multiple access tokens
 * creation exe over creation exe
 * orchestration by allocation priority "testThread.setPriority(2);" with help: "wait()", "notify()", and "notifyAll()"
 * Poison pill - last given job is a poison job to dynamically kill excess threads without monitor
 * 
 * Using a hybrid between Main Controller (and Worker) and Loose coupling
 * 
 * Thread-per-Node Model
 * 
 * Nodes:
 * MPI - SSH
 * 
 * serialize allows only 2 reference calls:
 * 1 - Thread Creation: The reference to the byte[] is passed from the main thread to the worker thread when the thread is created. This happens once per thread.
 * 2 - Within Thread Execution: Once the thread starts, it uses the byte[] reference to deserialize the data. This usage does not involve additional communication between the main thread and the worker thread; it's internal to the thread.
 * > So, in total, the reference is communicated twice per thread: once during thread creation and then internally within each thread for deserialization.
 * 
 * Should know:
 * Beowulf
 * DMA
 * Computational Grids
 * Cloud
 * Threads
 * Pools
 * Blocking
 * Scheduler
 * SOAP
 * jobs
 * parse
 * distfile system
 * 
 * Thread instance = new instance(); instance.start(); <-- to make and run thread
 * instance.join() <-- to wait for thread to finish
 * 
 * Code inside the synchronized method is the critical section that needs to be protected from concurrent access.
 * synchronized: Ensures that only one thread at a time can execute this method or block.
 * 
 * volatile - lightweight version of atomic
*/ 

/* FORBIDDEN:
 * "synchronized [name]{}" - "public List<E> list = Collections.synchronizedList(new ArrayList<E>());"
 				           - "private final Object myLock = new Object();"
 * executor class
 */

/*
System.out.println( Runtime.getRuntime().availableProcessors() );
//^ shows available processors for efficient threads.
//^ taken from: https://www.tutorialspoint.com/get-number-of-available-processors-in-java
*/

/*Networking:
 * MPI
 * API for network env
 * results are usually left on the node unless retrieved
 * prefered to have same compilers and images
 * head node and slave nodes
 * 
 * Program looks like:
 * - Include MPI library
 * - MPI_INIT(...) - start network env
 * - MPI_COMM_RANK(...) - threads
 * - MPI_COMM_SIZE(...) - get number of processors in cluster
 * - MPI_FINALISE
 * 
 * LAB8 - AtomicInteger is better than int as it gives more accurate results due to
 * eliminating race conditions.
 * > thread help: guarded blocks , immutable objects, atomic access, and synchronized methods
 * 
 * LAB9 - 
*/
/* Ass
 * Can use tables to compare task program speed
 * Can set limits with justification and methodology like random integers only 0-9
 * task 3 - each imaginary computer is just one thread
 * - passed jobs must have literals instead of referances
 * 
 * Task 2 and 3 threads safety like no racing
 *
 * Task 4 - add random % funct to make jobs fail except main thread
 * - good fail % is 90%
 * - Assume only the jobs fail not the threads
 * 
 *
*/
package redundant;


