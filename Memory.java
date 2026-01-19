import java.util.Arrays;

public class Memory {
    public static String[] ram = new String[1024];
    private static final String nullValue = "0000000000000000";


    //each address can hold 16 bits
    // there are 256 addresses

    public static String read(String address){
        int decValue = 0;
        int base = 1;

        //doesn't iterate endlessly
        int len = address.length();
        //count down backwards
        for (int i = len - 1; i >= 0; i--) {
            if (address.charAt(i) == '1')
                decValue += base;
            base = base * 2;
            //double each time
        }

        return ram[decValue];
    }

    // writes the instruction to the first empty address
    public static void write(String instruction){
        int count = 0;

        while (ram[count] != null){
            count++;
        }

        ram[count] = instruction;
    }

    public static void write(String instruction, String address){
        int decValue = 0;
        int base = 1;

        //doesn't iterate endlessly
        int len = address.length();
        //count down backwards
        for (int i = len - 1; i >= 0; i--) {
            if (address.charAt(i) == '1')
                decValue += base;
            base = base * 2;
            //double each time
        }

        ram[decValue] = instruction;
    }
}
