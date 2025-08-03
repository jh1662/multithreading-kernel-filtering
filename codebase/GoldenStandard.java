public class GoldenStandard {
	//: set-up.
	//: kernels declared in this way to allow other developers to easily manipulate its elements' value
	private int[][] kernelSharpen = { 
		{0, -1, 0},
		{-1, 5, -1}, 
		{0, -1, 0}
	};
	private int[][] kernelEdgeDetection = { 
		//^ also called as "outline" kernel
		{-1, -1, -1},
		{-1, 8, -1},
		{-1, -1, -1}
	};
	
	public int[][] apply(int[][] matrixInput){
		matrixInput = applyKernel(1 , matrixInput);
		//^ Apply the "Sharpen" kernel to the generated matrix
		matrixInput = applyKernel(2 , matrixInput);
		//^ Apply the "Edge-Detection" kernel to the resulting
		//^ matrix of the "Sharpen" kernel application.
		return matrixInput;
	}
	
	public int[][] applyKernel(int kernelType, int[][] matrixInput) {
		int[][] matrixResult = new int[matrixInput.length][matrixInput[0].length];
		//^ set-up
		//: apply kernel to each of the matrix elements
		for (int yAxis = 0; yAxis < matrixInput.length; yAxis++) {
			for (int xAxis = 0; xAxis < matrixInput[0].length; xAxis++) {
				switch(kernelType) {
				case 1: matrixResult[yAxis][xAxis] = this.element(kernelSharpen, matrixInput, yAxis, xAxis); break;
				default: matrixResult[yAxis][xAxis] = this.element(kernelEdgeDetection, matrixInput, yAxis, xAxis); break;
				//^ when kernelType == 2
				}
			}
		}
		return matrixResult;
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
}

