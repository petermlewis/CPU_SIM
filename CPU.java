public class CPU {
    private String PC;
    private String MAR;
    private String MDR;
    public String CIR;

    //General Purpose Registers
    private String R0;
    private String R1;
    private String R2;
    private String R3;

    public CPU(String address){
        PC = address;
        MAR = "";// = 0;//new int[16];
        MDR = "";
        CIR = "";

        R0 = "0000000000000000";
        R1 = "0000000000000000";
        R2 = "0000000000000000";
        R3 = "0000000000000000";
    }

    // first address is put into MAR
    // instruction is fetched from RAM
    public void fetch(){
        MAR = PC;

        String instruction = Memory.read(MAR);
        //iterates PC by 1
        // maintain order of 0s for accurate counting
        PC = String.format("%16s",Integer.toBinaryString(Integer.parseInt(PC, 2) + 1)).replace(' ', '0');

        MDR = instruction;
        CIR = instruction;

        System.out.println("NEXT INSTRUCTION AT: "+CIR);
    }

    public String[]  decodeInstruction(){
        // from right to left is 0 to 15
        // 15 14 13 12 11 10 9 8...... 4 3 2 1 0
        // opCode ----|-Reg-|--------Address

        // opCode is always in bits 12-15 (for 16 bit instruction)
        String opCode = CIR.substring(0,4);
        String register = CIR.substring(4,6);
        String address = CIR.substring(6,16);

        //sets the operation based on the opCode
        String currentOpCode = "";

        //decodes the binary into a code word
        if (opCode.equals("0001")){
            currentOpCode = "LOAD"; // loads data from memory to register
        }else if(opCode.equals("0010")){
            currentOpCode = "STORE"; // stores data in memory from register
        }else if(opCode.equals("0011")){
            currentOpCode = "ADD"; // adds a value to a value in a register
        }else if(opCode.equals("0100")){
            currentOpCode = "SUB"; // takes a value away from the value in the register.
        }

        //sets the current register based on decoded instruction
        //int[] currentRegister = new int[16];
        String currentRegName = "";

        if (register.equals("00")){
            currentRegName = "R0";
        } else if(register.equals("01")){
            currentRegName = "R1";
        }else if(register.equals("10")){
            currentRegName = "R2";
        }else if(register.equals("11")){
            currentRegName = "R3";
        }

        System.out.println(currentOpCode +" "+ currentRegName +" "+ address);
        String[] decodedInstruction = new String[]{currentOpCode, currentRegName, address};

        return decodedInstruction;
    }

    //executes the instruction
    public void execute(String[] decodedInstruction){
        String operation = decodedInstruction[0];
        String register = decodedInstruction[1];
        String memAddress = decodedInstruction[2];

        if (operation.equals("ADD")){
            ADD(memAddress,register);
        } else if (operation.equals("SUB")){
            SUB(memAddress,register);
        } else if (operation.equals("LOAD")){
            LOAD(memAddress, register);
        } else if (operation.equals("STORE")){
            STORE(memAddress, register);

        }
    }

    public void ADD(String addressOfValueToAdd, String registerToAddTo){
        String resultantRegister = "0000000000000000";
        String duplicatedRegister = "0000000000000000";


        //works out register to add value to
        if (registerToAddTo.equals("R0")){
            duplicatedRegister = R0;
        } else if (registerToAddTo.equals("R1")){
            duplicatedRegister = R1;
        }else if (registerToAddTo.equals("R2")){
            duplicatedRegister = R2;
        }else if (registerToAddTo.equals("R3")){
            duplicatedRegister = R3;
        }


        resultantRegister = binaryAddition(Memory.read(addressOfValueToAdd), duplicatedRegister);

        //puts calculated value into correct register
        if (registerToAddTo.equals("R0")){
            R0 = resultantRegister;
        } else if (registerToAddTo.equals("R1")){
            R1 = resultantRegister;
        } else if (registerToAddTo.equals("R2")){
            R2 = resultantRegister;
        } else if (registerToAddTo.equals("R3")){
            R3 = resultantRegister;
        }

        //registerToAddTo = resultantRegister;
    }

    static String findTwosComplement(StringBuffer str)    {
        int n = str.length();

        // Traverse the string to get first '1' from
        // the last of string
        int i;
        for (i = n-1; i >= 0; i--) {
            if (str.charAt(i) == '1') {
                break;
            }
        }

        // If there exists no '1' concat 1 at the
        // starting of string
        if (i == -1) {
            return "0000000000000000";
        }

        // Continue traversal after the position of
        // first '1'
        for (int k = i-1 ; k >= 0; k--){
            //Just flip the values
            if (str.charAt(k) == '1')
                str.replace(k, k+1, "0");
            else
                str.replace(k, k+1, "1");
        }

        // return the modified string
        return str.toString();
    }

   //SUBTRACTS the value from the register, using twos complement to represent negative value
    public void SUB(String addressOfValueToSubtract, String registerToSubtractFromName){
        String result = "";// = registerToSubtractFromName - valueToSubtract
        String valueOfRegisterToSubtractFrom = "";

        //find the register to take away from
        if (registerToSubtractFromName.equals("R0")){
            valueOfRegisterToSubtractFrom = R0;
        } else if (registerToSubtractFromName.equals("R1")){
            valueOfRegisterToSubtractFrom = R1;
        }else if (registerToSubtractFromName.equals("R2")){
            valueOfRegisterToSubtractFrom = R2;
        }else if (registerToSubtractFromName.equals("R3")){
            valueOfRegisterToSubtractFrom = R3;
        }

        // to get twos complement of a value, invert digits, add 1
        StringBuffer valueForTwosComplement = new StringBuffer(Memory.read(addressOfValueToSubtract));
        String twosComp = findTwosComplement(valueForTwosComplement);

        // put into arrays for easier addition
        result = binaryAddition(valueOfRegisterToSubtractFrom, twosComp);

        //puts calculated value into correct register
        if (registerToSubtractFromName.equals("R0")){
            R0 = result;
        } else if (registerToSubtractFromName.equals("R1")){
            R1 = result;
        } else if (registerToSubtractFromName.equals("R2")){
            R2 = result;
        } else if (registerToSubtractFromName.equals("R3")){
            R3 = result;
        }

    }

    public String binaryAddition(String value1, String value2){
        int[] resultArray = new int[16];
        String result = "0000000000000000";
        System.out.println(value1);

        int[] value1Array = new int[16];
        for (int i = 0; i < value1Array.length; i++){
            value1Array[i] = Integer.parseInt(String.valueOf(value1.charAt(i)));
        }

        int[] value2Array = new int[16];
        for (int i = 0; i < value2Array.length; i++){
            value2Array[i] = Integer.parseInt(String.valueOf(value2.charAt(i)));
        }

        int carry = 0;
        for (int i = resultArray.length-1; i > 0; i--){
            //base case, easy, 0 + 1
            int columnSum = value1Array[i] + value2Array[i];

            resultArray[i] = columnSum % 2;
            carry = columnSum / 2;
        }

        //turn back into string
        for (int i=0; i < resultArray.length; i++){
            result = result.substring(0,i) + resultArray[i] + result.substring(i+1);
        }

        return result;
    }

    public void LOAD(String address, String registerToLoadDataInName){
        String valueOfRegisterToLoadDataInto = "";
        String dataToPutIn = Memory.read(address);
        System.out.println(dataToPutIn);

        //find the register to take away from
        if (registerToLoadDataInName.equals("R0")){
            R0 = dataToPutIn;
        } else if (registerToLoadDataInName.equals("R1")){
            R1 = dataToPutIn;
        }else if (registerToLoadDataInName.equals("R2")){
            R2 = dataToPutIn;
        }else if (registerToLoadDataInName.equals("R3")){
            R3 = dataToPutIn;
        }
    }

    public void STORE(String address, String registerToMoveDataFromName){

        //find the register to take away from
        if (registerToMoveDataFromName.equals("R0")){
            Memory.write(R0, address);
            R0 = "0000000000000000";
        } else if (registerToMoveDataFromName.equals("R1")){
            Memory.write(R0, address);
            R1 = "0000000000000000";
        }else if (registerToMoveDataFromName.equals("R2")){
            Memory.write(R0, address);
            R2 = "0000000000000000";
        }else if (registerToMoveDataFromName.equals("R3")){
            Memory.write(R0, address);
            R3 = "0000000000000000";
        }
    }

    public void displayRegisters(){
        System.out.println();
        System.out.println("REGISTERS:");
        System.out.println("R0: "+R0);
        System.out.println("R1: "+R1);
        System.out.println("R2: "+R2);
        System.out.println("R3: "+R3);

    }
    // ALU
    // PC
    // ACC
    // MDR / GENERAL REGISTERS
}
