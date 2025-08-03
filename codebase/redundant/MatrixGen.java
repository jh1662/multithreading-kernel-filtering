package redundant;
import java.util.Random;
//^ imports

public class MatrixGen {
	//: set-up
	private  Random rand = new Random();
	//^ random integer generator
	public int[][] matrix = new int[2][3];
	//^ setting up matrix's dimensions (10,000x10,000)
	//^ other developers can easily change matrix size as long as its not below 1x1
	
	public MatrixGen() { fill(); }
	//^ execute upon instantiation 	
	
	private void fill(){
		//* fill matrix with random integers (0-9)
		for (int yAxis = 0; yAxis < this.matrix.length; yAxis++) {
			for (int xAxis = 0; xAxis < this.matrix.length; xAxis++) {
				this.matrix[yAxis][xAxis] = rand.nextInt(10);
				//^ assign random integer to subjected element
			}
		}
	}	
}
