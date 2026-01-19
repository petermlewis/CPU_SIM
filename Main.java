import java.util.Arrays;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        /*
        * CPU SIMULATOR
        * - ALU
        * - RAM
        * - REGISTERS
        * - CU
        * - PC
        * */

        //initialise memory with first instruction
        // instruction will be array for easier cutting

        String[] program = new String[] {"0001000000001010",
        "0001010000001010" ,
        "0011110000001010" ,
        "0100110000001010"  ,
        "0011000000001010"  ,
        "0100010000001010" ,
        "0010110000001010"  ,
        "0010100000001010"  };

        Memory.write("0000000000001111", "00001010");

        for (String instruction: program){
            Memory.write(instruction);
        }
        //address of next instruction to be executed
        String address = "0000000000000000";

        CPU thisCPU = new CPU(address);

        for (int i=0; i < 8; i++) {
            System.out.println("PASS " + i);
            thisCPU.fetch();
            String[] decodedInstruction = thisCPU.decodeInstruction();
            thisCPU.execute(decodedInstruction);

            thisCPU.displayRegisters();
            System.out.println();
        }
    }
}